package com.bookstore.security;

import com.bookstore.exceptions.ErrorMessages;

public class Authorized {

    private Authorized() {throw new IllegalStateException(ErrorMessages.UTIL_CLASS);}

    public static final String USER = 
        "hasAuthority('USER') || hasAuthority('ADMIN')";

    public static final String ADMIN = 
        "hasAuthority('ADMIN')";
}
