package com.iflytek.skillhub.auth.ldap;

import com.iflytek.skillhub.auth.exception.AuthFlowException;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.naming.AuthenticationException;
import javax.naming.Context;
import javax.naming.NameClassPair;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "skillhub.auth.ldap", name = "enabled", havingValue = "true")
public class JndiLdapDirectoryClient implements LdapDirectoryClient {

    private final LdapAuthProperties properties;
    private final LdapContextFactory contextFactory;

    public JndiLdapDirectoryClient(LdapAuthProperties properties, LdapContextFactory contextFactory) {
        this.properties = properties;
        this.contextFactory = contextFactory;
    }

    @Override
    public LdapUser authenticate(String username, String password) {
        String normalizedUsername = normalizeUsername(username);
        if (!LdapAuthProperties.hasText(normalizedUsername) || !LdapAuthProperties.hasText(password)) {
            throw invalidCredentials();
        }

        properties.validateForAuthentication();
        DirContext serviceContext = openServiceContext();
        NamingEnumeration<SearchResult> results = null;
        try {
            results = serviceContext.search(
                properties.effectiveUserSearchBase(),
                properties.getUserSearchFilter(),
                new Object[] {normalizedUsername},
                searchControls()
            );
            LdapUser user = resolveSingleUser(results, normalizedUsername);
            bindAsUser(user.dn(), password);
            return user;
        } catch (AuthFlowException ex) {
            throw ex;
        } catch (NamingException ex) {
            throw unavailable(ex);
        } finally {
            closeQuietly(results);
            closeQuietly(serviceContext);
        }
    }

    private DirContext openServiceContext() {
        try {
            return contextFactory.create(properties.getBindDn(), properties.getBindPassword());
        } catch (NamingException ex) {
            throw unavailable(ex);
        }
    }

    private LdapUser resolveSingleUser(NamingEnumeration<SearchResult> results, String requestedUsername)
            throws NamingException {
        if (!results.hasMore()) {
            throw invalidCredentials();
        }

        SearchResult result = results.next();
        if (results.hasMore()) {
            throw invalidCredentials();
        }
        return toLdapUser(result, requestedUsername);
    }

    private LdapUser toLdapUser(SearchResult result, String requestedUsername) throws NamingException {
        Attributes attributes = result.getAttributes();
        String dn = resolveDn(result);
        String username = firstPresent(attributeValue(attributes, properties.getUsernameAttribute()), requestedUsername);
        String displayName = firstPresent(attributeValue(attributes, properties.getDisplayNameAttribute()), username);
        String email = attributeValue(attributes, properties.getEmailAttribute());
        return new LdapUser(dn, username, displayName, email);
    }

    private void bindAsUser(String userDn, String password) {
        DirContext userContext = null;
        try {
            userContext = contextFactory.create(userDn, password);
        } catch (AuthenticationException ex) {
            throw invalidCredentials();
        } catch (NamingException ex) {
            throw unavailable(ex);
        } finally {
            closeQuietly(userContext);
        }
    }

    private SearchControls searchControls() {
        SearchControls controls = new SearchControls();
        controls.setSearchScope(properties.userSearchScopeValue());
        controls.setCountLimit(2);
        controls.setReturningAttributes(returningAttributes());
        return controls;
    }

    private String[] returningAttributes() {
        Set<String> attributes = new LinkedHashSet<>();
        addIfPresent(attributes, properties.getUsernameAttribute());
        addIfPresent(attributes, properties.getDisplayNameAttribute());
        addIfPresent(attributes, properties.getEmailAttribute());
        return attributes.toArray(String[]::new);
    }

    private static void addIfPresent(Set<String> values, String value) {
        if (LdapAuthProperties.hasText(value)) {
            values.add(value.trim());
        }
    }

    private String resolveDn(SearchResult result) throws NamingException {
        String nameInNamespace = nameInNamespace(result);
        if (LdapAuthProperties.hasText(nameInNamespace)) {
            return nameInNamespace;
        }

        String resultName = result.getName();
        if (!LdapAuthProperties.hasText(resultName)) {
            throw invalidCredentials();
        }
        if (result.isRelative()) {
            return appendDn(resultName, properties.effectiveUserSearchBase());
        }
        return resultName;
    }

    private static String nameInNamespace(NameClassPair result) throws NamingException {
        try {
            return result.getNameInNamespace();
        } catch (UnsupportedOperationException ex) {
            return null;
        }
    }

    private static String appendDn(String childDn, String parentDn) {
        if (!LdapAuthProperties.hasText(parentDn)) {
            return childDn;
        }
        return childDn + "," + parentDn;
    }

    private static String attributeValue(Attributes attributes, String attributeName) throws NamingException {
        if (attributes == null || !LdapAuthProperties.hasText(attributeName)) {
            return null;
        }
        Attribute attribute = attributes.get(attributeName);
        if (attribute == null || attribute.get() == null) {
            return null;
        }
        String value = String.valueOf(attribute.get()).trim();
        return LdapAuthProperties.hasText(value) ? value : null;
    }

    private static String firstPresent(String... values) {
        for (String value : values) {
            if (LdapAuthProperties.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static String normalizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    private static AuthFlowException invalidCredentials() {
        return new AuthFlowException(HttpStatus.UNAUTHORIZED, "error.auth.ldap.invalidCredentials");
    }

    private static AuthFlowException unavailable(NamingException cause) {
        AuthFlowException exception = new AuthFlowException(HttpStatus.SERVICE_UNAVAILABLE, "error.auth.ldap.unavailable");
        exception.initCause(cause);
        return exception;
    }

    private static void closeQuietly(NamingEnumeration<?> enumeration) {
        if (enumeration == null) {
            return;
        }
        try {
            enumeration.close();
        } catch (NamingException ignored) {
            // Close failures do not affect the authentication result.
        }
    }

    private static void closeQuietly(Context context) {
        if (context == null) {
            return;
        }
        try {
            context.close();
        } catch (NamingException ignored) {
            // Close failures do not affect the authentication result.
        }
    }
}
