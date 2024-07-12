package com.bookstore.security;

import org.springframework.security.core.GrantedAuthority;

import com.bookstore.enums.Role;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SimpleGrantedAuthority implements GrantedAuthority {

    private Role role;

    @Override
    public String getAuthority() {
        return role.toString();
    }

}
