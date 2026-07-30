package com.iflytek.skillhub.auth.ldap;

import com.iflytek.skillhub.auth.exception.AuthFlowException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "skillhub.auth.ldap")
public class LdapAuthProperties {

    private boolean enabled = false;
    private String url = "";
    private String baseDn = "";
    private String bindDn = "";
    private String bindPassword = "";
    private String userSearchBase = "";
    private String userSearchScope = "subtree";
    private String userSearchFilter = "(uid={0})";
    private String usernameAttribute = "uid";
    private String displayNameAttribute = "cn";
    private String emailAttribute = "mail";
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration readTimeout = Duration.ofSeconds(5);

    void validateForAuthentication() {
        List<String> missing = new ArrayList<>();
        requireText(url, "url", missing);
        requireText(bindDn, "bindDn", missing);
        requireText(bindPassword, "bindPassword", missing);
        requireText(effectiveUserSearchBase(), "userSearchBase", missing);
        requireText(userSearchFilter, "userSearchFilter", missing);
        if (hasText(userSearchFilter) && !userSearchFilter.contains("{0}")) {
            missing.add("userSearchFilter");
        }
        requireText(usernameAttribute, "usernameAttribute", missing);
        if (!missing.isEmpty()) {
            throw new AuthFlowException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "error.auth.ldap.configInvalid",
                String.join(", ", missing)
            );
        }
    }

    int userSearchScopeValue() {
        return switch (valueOrEmpty(userSearchScope).toLowerCase(Locale.ROOT)) {
            case "object", "base" -> javax.naming.directory.SearchControls.OBJECT_SCOPE;
            case "onelevel", "one", "single" -> javax.naming.directory.SearchControls.ONELEVEL_SCOPE;
            case "subtree", "sub" -> javax.naming.directory.SearchControls.SUBTREE_SCOPE;
            default -> throw new AuthFlowException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "error.auth.ldap.configInvalid",
                "userSearchScope"
            );
        };
    }

    String effectiveUserSearchBase() {
        String searchBase = valueOrEmpty(userSearchBase).trim();
        String rootDn = valueOrEmpty(baseDn).trim();
        if (!hasText(searchBase)) {
            return rootDn;
        }
        if (!hasText(rootDn) || searchBase.toLowerCase(Locale.ROOT).endsWith(rootDn.toLowerCase(Locale.ROOT))) {
            return searchBase;
        }
        return searchBase + "," + rootDn;
    }

    private static void requireText(String value, String name, List<String> missing) {
        if (!hasText(value)) {
            missing.add(name);
        }
    }

    static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getBaseDn() {
        return baseDn;
    }

    public void setBaseDn(String baseDn) {
        this.baseDn = baseDn;
    }

    public String getBindDn() {
        return bindDn;
    }

    public void setBindDn(String bindDn) {
        this.bindDn = bindDn;
    }

    public String getBindPassword() {
        return bindPassword;
    }

    public void setBindPassword(String bindPassword) {
        this.bindPassword = bindPassword;
    }

    public String getUserSearchBase() {
        return userSearchBase;
    }

    public void setUserSearchBase(String userSearchBase) {
        this.userSearchBase = userSearchBase;
    }

    public String getUserSearchScope() {
        return userSearchScope;
    }

    public void setUserSearchScope(String userSearchScope) {
        this.userSearchScope = userSearchScope;
    }

    public String getUserSearchFilter() {
        return userSearchFilter;
    }

    public void setUserSearchFilter(String userSearchFilter) {
        this.userSearchFilter = userSearchFilter;
    }

    public String getUsernameAttribute() {
        return usernameAttribute;
    }

    public void setUsernameAttribute(String usernameAttribute) {
        this.usernameAttribute = usernameAttribute;
    }

    public String getDisplayNameAttribute() {
        return displayNameAttribute;
    }

    public void setDisplayNameAttribute(String displayNameAttribute) {
        this.displayNameAttribute = displayNameAttribute;
    }

    public String getEmailAttribute() {
        return emailAttribute;
    }

    public void setEmailAttribute(String emailAttribute) {
        this.emailAttribute = emailAttribute;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }
}
