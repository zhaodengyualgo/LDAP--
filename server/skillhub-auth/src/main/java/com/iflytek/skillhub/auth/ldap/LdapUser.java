package com.iflytek.skillhub.auth.ldap;

public record LdapUser(
    String dn,
    String username,
    String displayName,
    String email
) {}
