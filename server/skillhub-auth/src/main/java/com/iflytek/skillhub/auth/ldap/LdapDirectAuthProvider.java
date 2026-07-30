package com.iflytek.skillhub.auth.ldap;

import com.iflytek.skillhub.auth.direct.DirectAuthProvider;
import com.iflytek.skillhub.auth.direct.DirectAuthRequest;
import com.iflytek.skillhub.auth.exception.AuthFlowException;
import com.iflytek.skillhub.auth.identity.IdentityBindingService;
import com.iflytek.skillhub.auth.oauth.AccountDisabledException;
import com.iflytek.skillhub.auth.oauth.AccountPendingException;
import com.iflytek.skillhub.auth.oauth.OAuthClaims;
import com.iflytek.skillhub.auth.rbac.PlatformPrincipal;
import com.iflytek.skillhub.domain.user.UserStatus;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "skillhub.auth.ldap", name = "enabled", havingValue = "true")
public class LdapDirectAuthProvider implements DirectAuthProvider {

    static final String PROVIDER_CODE = "ldap";

    private final LdapDirectoryClient directoryClient;
    private final IdentityBindingService identityBindingService;

    public LdapDirectAuthProvider(LdapDirectoryClient directoryClient,
                                  IdentityBindingService identityBindingService) {
        this.directoryClient = directoryClient;
        this.identityBindingService = identityBindingService;
    }

    @Override
    public String providerCode() {
        return PROVIDER_CODE;
    }

    @Override
    public String displayName() {
        return "LDAP";
    }

    @Override
    public PlatformPrincipal authenticate(DirectAuthRequest request) {
        String username = normalizeUsername(request.username());
        String password = request.password();
        if (!LdapAuthProperties.hasText(username) || !LdapAuthProperties.hasText(password)) {
            throw new AuthFlowException(HttpStatus.UNAUTHORIZED, "error.auth.ldap.invalidCredentials");
        }

        LdapUser user = directoryClient.authenticate(username, password);
        OAuthClaims claims = toClaims(user, username);
        try {
            return identityBindingService.bindOrCreate(claims, UserStatus.ACTIVE);
        } catch (AccountDisabledException ex) {
            throw forbidden("error.auth.ldap.accountDisabled", ex);
        } catch (AccountPendingException ex) {
            throw forbidden("error.auth.ldap.accountPending", ex);
        }
    }

    private static OAuthClaims toClaims(LdapUser user, String requestedUsername) {
        String username = firstPresent(user.username(), requestedUsername);
        String displayName = firstPresent(user.displayName(), username, user.dn());
        String email = normalizeNullable(user.email());

        Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("ldap_dn", user.dn());
        extra.put("ldap_username", username);

        return new OAuthClaims(
            PROVIDER_CODE,
            user.dn(),
            email,
            email != null,
            displayName,
            extra
        );
    }

    private static String normalizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    private static String normalizeNullable(String value) {
        if (!LdapAuthProperties.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private static String firstPresent(String... values) {
        for (String value : values) {
            if (LdapAuthProperties.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static AuthFlowException forbidden(String messageCode, RuntimeException cause) {
        AuthFlowException exception = new AuthFlowException(HttpStatus.FORBIDDEN, messageCode);
        exception.initCause(cause);
        return exception;
    }
}
