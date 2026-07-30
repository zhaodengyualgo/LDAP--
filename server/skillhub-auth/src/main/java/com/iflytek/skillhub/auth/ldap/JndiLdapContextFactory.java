package com.iflytek.skillhub.auth.ldap;

import java.time.Duration;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "skillhub.auth.ldap", name = "enabled", havingValue = "true")
public class JndiLdapContextFactory implements LdapContextFactory {

    private static final long DEFAULT_TIMEOUT_MILLIS = 5_000L;

    private final LdapAuthProperties properties;

    public JndiLdapContextFactory(LdapAuthProperties properties) {
        this.properties = properties;
    }

    @Override
    public DirContext create(String principal, String credentials) throws NamingException {
        Hashtable<String, Object> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, properties.getUrl());
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, principal);
        env.put(Context.SECURITY_CREDENTIALS, credentials);
        env.put(Context.REFERRAL, "ignore");
        env.put("com.sun.jndi.ldap.connect.timeout", String.valueOf(timeoutMillis(properties.getConnectTimeout())));
        env.put("com.sun.jndi.ldap.read.timeout", String.valueOf(timeoutMillis(properties.getReadTimeout())));
        return new InitialDirContext(env);
    }

    private static long timeoutMillis(Duration timeout) {
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            return DEFAULT_TIMEOUT_MILLIS;
        }
        return timeout.toMillis();
    }
}
