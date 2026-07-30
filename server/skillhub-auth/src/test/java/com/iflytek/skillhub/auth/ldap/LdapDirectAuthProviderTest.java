package com.iflytek.skillhub.auth.ldap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.iflytek.skillhub.auth.direct.DirectAuthRequest;
import com.iflytek.skillhub.auth.exception.AuthFlowException;
import com.iflytek.skillhub.auth.identity.IdentityBindingService;
import com.iflytek.skillhub.auth.oauth.AccountDisabledException;
import com.iflytek.skillhub.auth.oauth.AccountPendingException;
import com.iflytek.skillhub.auth.oauth.OAuthClaims;
import com.iflytek.skillhub.auth.rbac.PlatformPrincipal;
import com.iflytek.skillhub.domain.user.UserStatus;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LdapDirectAuthProviderTest {

    @Mock
    private LdapDirectoryClient directoryClient;

    @Mock
    private IdentityBindingService identityBindingService;

    private LdapDirectAuthProvider provider;

    @BeforeEach
    void setUp() {
        provider = new LdapDirectAuthProvider(directoryClient, identityBindingService);
    }

    @Test
    void providerMetadataShouldExposeLdapDirectProvider() {
        assertThat(provider.providerCode()).isEqualTo("ldap");
        assertThat(provider.displayName()).isEqualTo("LDAP");
    }

    @Test
    void authenticateShouldBindDirectoryUserToSkillHubAccount() {
        LdapUser ldapUser = new LdapUser(
            "uid=alice,ou=Internal,ou=Users,dc=example,dc=test",
            "alice",
            "Alice Chen",
            "alice@ldap.test"
        );
        PlatformPrincipal expectedPrincipal = new PlatformPrincipal(
            "usr_ldap_1",
            "Alice Chen",
            "alice@ldap.test",
            null,
            "ldap",
            Set.of("USER")
        );
        given(directoryClient.authenticate("alice", "Secret123!")).willReturn(ldapUser);
        given(identityBindingService.bindOrCreate(any(OAuthClaims.class), eq(UserStatus.ACTIVE)))
            .willReturn(expectedPrincipal);

        PlatformPrincipal principal = provider.authenticate(new DirectAuthRequest("alice", "Secret123!"));

        assertThat(principal).isEqualTo(expectedPrincipal);
        ArgumentCaptor<OAuthClaims> claimsCaptor = ArgumentCaptor.forClass(OAuthClaims.class);
        verify(identityBindingService).bindOrCreate(claimsCaptor.capture(), eq(UserStatus.ACTIVE));
        OAuthClaims claims = claimsCaptor.getValue();
        assertThat(claims.provider()).isEqualTo("ldap");
        assertThat(claims.subject()).isEqualTo("uid=alice,ou=Internal,ou=Users,dc=example,dc=test");
        assertThat(claims.providerLogin()).isEqualTo("Alice Chen");
        assertThat(claims.email()).isEqualTo("alice@ldap.test");
        assertThat(claims.emailVerified()).isTrue();
        assertThat(claims.extra())
            .containsEntry("ldap_username", "alice")
            .containsEntry("ldap_dn", "uid=alice,ou=Internal,ou=Users,dc=example,dc=test");
    }

    @Test
    void authenticateShouldFallbackToUsernameWhenDisplayNameIsMissing() {
        LdapUser ldapUser = new LdapUser(
            "uid=bob,ou=Internal,ou=Users,dc=example,dc=test",
            "bob",
            null,
            null
        );
        PlatformPrincipal expectedPrincipal = new PlatformPrincipal(
            "usr_ldap_2",
            "bob",
            null,
            null,
            "ldap",
            Set.of("USER")
        );
        given(directoryClient.authenticate("bob", "Secret123!")).willReturn(ldapUser);
        given(identityBindingService.bindOrCreate(any(OAuthClaims.class), eq(UserStatus.ACTIVE)))
            .willReturn(expectedPrincipal);

        PlatformPrincipal principal = provider.authenticate(new DirectAuthRequest("bob", "Secret123!"));

        assertThat(principal).isEqualTo(expectedPrincipal);
        ArgumentCaptor<OAuthClaims> claimsCaptor = ArgumentCaptor.forClass(OAuthClaims.class);
        verify(identityBindingService).bindOrCreate(claimsCaptor.capture(), eq(UserStatus.ACTIVE));
        assertThat(claimsCaptor.getValue().providerLogin()).isEqualTo("bob");
        assertThat(claimsCaptor.getValue().emailVerified()).isFalse();
    }

    @Test
    void authenticateShouldRejectBlankPasswordWithoutContactingDirectory() {
        assertThatThrownBy(() -> provider.authenticate(new DirectAuthRequest("alice", " ")))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.invalidCredentials");
            });

        verifyNoInteractions(directoryClient, identityBindingService);
    }

    @Test
    void authenticateShouldTranslateDisabledPlatformAccountForDirectLogin() {
        LdapUser ldapUser = new LdapUser(
            "uid=alice,ou=Internal,ou=Users,dc=example,dc=test",
            "alice",
            "Alice Chen",
            "alice@ldap.test"
        );
        given(directoryClient.authenticate("alice", "Secret123!")).willReturn(ldapUser);
        given(identityBindingService.bindOrCreate(any(OAuthClaims.class), eq(UserStatus.ACTIVE)))
            .willThrow(new AccountDisabledException());

        assertThatThrownBy(() -> provider.authenticate(new DirectAuthRequest("alice", "Secret123!")))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.accountDisabled");
            });
    }

    @Test
    void authenticateShouldTranslatePendingPlatformAccountForDirectLogin() {
        LdapUser ldapUser = new LdapUser(
            "uid=alice,ou=Internal,ou=Users,dc=example,dc=test",
            "alice",
            "Alice Chen",
            "alice@ldap.test"
        );
        given(directoryClient.authenticate("alice", "Secret123!")).willReturn(ldapUser);
        given(identityBindingService.bindOrCreate(any(OAuthClaims.class), eq(UserStatus.ACTIVE)))
            .willThrow(new AccountPendingException());

        assertThatThrownBy(() -> provider.authenticate(new DirectAuthRequest("alice", "Secret123!")))
            .isInstanceOfSatisfying(AuthFlowException.class, ex -> {
                assertThat(ex.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                assertThat(ex.getMessageCode()).isEqualTo("error.auth.ldap.accountPending");
            });
    }
}
