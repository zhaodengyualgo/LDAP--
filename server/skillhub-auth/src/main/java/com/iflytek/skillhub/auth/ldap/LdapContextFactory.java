package com.iflytek.skillhub.auth.ldap;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;

public interface LdapContextFactory {

    DirContext create(String principal, String credentials) throws NamingException;
}
