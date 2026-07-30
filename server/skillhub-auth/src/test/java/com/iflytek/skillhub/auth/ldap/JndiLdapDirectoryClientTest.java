package com.iflytek.skillhub.auth.ldap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.iflytek.skillhub.auth.exception.AuthFlowException;
import java.util.Arrays;
import javax.naming.AuthenticationException;
import javax.naming.CommunicationException;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class JndiLdapDirectoryClientTest {

    private static final String USER_DN = "uid=alice,ou=Internal,ou=Users,dc=example,dc=test";
    private static final String SERVICE_DN = "uid=svc-skillhub,ou=System,dc=example,dc=test";

    @Mock
    private LdapContextFactory contextFactory;

    @Mock
    private DirContext serviceContext;

    @Mock
    private DirContext userContext;

    @Mock
    private NamingEnumeration<SearchResult> searchResults;

    @Mock
    private SearchResult searchResult;

    @Mock
    private Attributes attributes;

    @Mock
    private Attribute uidAttribute;

    @Mock
    private Attribute cnAttribute;

    @Mock
    private Attribute mailAttribute;

    private LdapAuthProperties properties;

    @BeforeEach
    void setUp() {
        properties = new LdapAuthProperties();
        properties.setUrl("ldap://directory.example.test:389");
        properties.setBaseDn("dc=example,dc=test");
        properties.setBindDn(SERVICE_DN);
        properties.setBindPassword("service-secret");
        properties.setUserSearchBase("ou=Users,dc=example,dc=test");
        properties.setUserSearchFilter("(uid={0})");
        properties.setUsernameAttribute("uid");
        properties.setDisplayNameAttribute("cn");
        properties.setEmailAttribute("mail");
    }

    @Test
    void authenticateShouldSearchWithServiceBindThenBindAsFoundUser() throws Exception {
        given(contextFactory.create(SERVICE_DN, "service-secret"))
            .willReturn(serviceContext);
        given(contextFactory.create(USER_DN, "Secret123!")).willReturn(userContext);
        given(serviceContext.search(
            eq("ou=Users,dc=example,dc=test"),
            eq("(uid={0})"),
            argThat(args -> Arrays.equals(args, new Object[] {"alice"})),
            any(SearchControls.class)
        ))
            .willReturn(searchResults);
        given(searchResults.hasMore()).willReturn(true, false);
        given(searchResults.next()).willReturn(searchResult);
        given(searchResult.getNameInNamespace()).willReturn(USER_DN);
        given(searchResult.getAttributes()).willReturn(attributes);
        given(attributes.get("uid")).willReturn(uidAttribute);
        given(attributes.get("cn")).willReturn(cnAttribute);
        given(attributes.get("mail")).willReturn(mailAttribute);
        given(uidAttribute.get()).willReturn("alice");
        given(cnAttribute.get()).willReturn("Alice Chen");
        given(mailAttribute.get()).willReturn("alice@ldap.test");

        JndiLdapDirectoryClient client = new JndiLdapDirectoryClient(properties, contextFactory);

        LdapUser user = client.authenticate("alice", "Secret123!");

        assertThat(user.dn()).isEqualTo(USER_DN);
        assertThat(user.username()).isEqualTo("alice");
        assertThat(user.displayName()).isEqualTo("Alice Chen");
        assertThat(user.email()).isEqualTo("alice@ldap.test");
        ArgumentCaptor<SearchControls> controlsCaptor = ArgumentCaptor.forClass(SearchControls.class);
        verify(serviceContext).search(
            eq("ou=Users,dc=example,dc=test"),
            eq("(uid={0})"),
            argThat(args -> Arrays.equals(args, new Object[] {"alice"})),
            controlsCaptor.capture()
        );
        assertThat(controlsCaptor.getValue().getSearchScope()).isEqualTo(SearchControls.SUBTREE_SCOPE);

        InOrder inOrder = inOrder(contextFactory);
        inOrder.verify(contextFactory).create(SERVICE_DN, "service-secret");
        inOrder.verify(contextFactory).create(USER_DN, "Secret123!");
        verify(searchResults).close();
        verify(serviceContext).close();
        verify(userContext).close();
    }

    @Test
    void authenticateShouldRejectMissingUserAsInvalidCredentials() throws Exception {
        given(contextFactory.create(SERVICE_DN, "service-secret"))
            .willReturn(serviceContext);
        given(serviceContext.search(
            eq("ou=Users,dc=example,dc=test"),
            eq("(uid={0})"),
            argThat(args -> Arrays.equals(args, new Object[] {"missing"})),
            any(SearchControls.class)
        ))
            .willReturn(searchResults);
        given(searchResults.hasMore()).willReturn(false);

        JndiLdapDirectoryClient client = new JndiLdapDirectoryClient(properties, contextFactory);

        assertThatThrownBy(() -> client.authenticate("missing", "Secret123!"))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.invalidCredentials");
            });

        verify(contextFactory, never()).create(eq(USER_DN), any());
        verify(searchResults).close();
        verify(serviceContext).close();
    }

    @Test
    void authenticateShouldRejectFailedUserBindAsInvalidCredentials() throws Exception {
        given(contextFactory.create(SERVICE_DN, "service-secret"))
            .willReturn(serviceContext);
        given(contextFactory.create(USER_DN, "wrong-password")).willThrow(new AuthenticationException("invalid"));
        given(serviceContext.search(
            eq("ou=Users,dc=example,dc=test"),
            eq("(uid={0})"),
            argThat(args -> Arrays.equals(args, new Object[] {"alice"})),
            any(SearchControls.class)
        ))
            .willReturn(searchResults);
        given(searchResults.hasMore()).willReturn(true, false);
        given(searchResults.next()).willReturn(searchResult);
        given(searchResult.getNameInNamespace()).willReturn(USER_DN);
        given(searchResult.getAttributes()).willReturn(attributes);
        given(attributes.get("uid")).willReturn(uidAttribute);
        given(uidAttribute.get()).willReturn("alice");

        JndiLdapDirectoryClient client = new JndiLdapDirectoryClient(properties, contextFactory);

        assertThatThrownBy(() -> client.authenticate("alice", "wrong-password"))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.invalidCredentials");
            });

        verify(searchResults).close();
        verify(serviceContext).close();
    }

    @Test
    void authenticateShouldReportDirectoryConnectivityFailure() throws Exception {
        given(contextFactory.create(SERVICE_DN, "service-secret"))
            .willReturn(serviceContext);
        given(serviceContext.search(
            eq("ou=Users,dc=example,dc=test"),
            eq("(uid={0})"),
            argThat(args -> Arrays.equals(args, new Object[] {"alice"})),
            any(SearchControls.class)
        ))
            .willThrow(new CommunicationException("cannot connect"));

        JndiLdapDirectoryClient client = new JndiLdapDirectoryClient(properties, contextFactory);

        assertThatThrownBy(() -> client.authenticate("alice", "Secret123!"))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.unavailable");
            });

        verify(serviceContext).close();
    }

    @Test
    void authenticateShouldRejectSearchFilterThatDoesNotUseLoginName() {
        properties.setUserSearchFilter("(objectClass=inetOrgPerson)");
        JndiLdapDirectoryClient client = new JndiLdapDirectoryClient(properties, contextFactory);

        assertThatThrownBy(() -> client.authenticate("alice", "Secret123!"))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.configInvalid");
            });

        verifyNoInteractions(contextFactory);
    }
}
