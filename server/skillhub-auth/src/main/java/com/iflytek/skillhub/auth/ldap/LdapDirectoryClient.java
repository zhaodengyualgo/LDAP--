package com.iflytek.skillhub.auth.ldap;

public interface LdapDirectoryClient {

    LdapUser authenticate(String username, String password);
}
