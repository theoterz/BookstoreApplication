package com.bookstore.security;

import java.util.Collection;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@RequiredArgsConstructor
public class BookstoreUserDetails implements UserDetails {
  private final String username;
  private final Collection<SimpleGrantedAuthority> authorities;
  @Getter private final String fullName;
  @Getter private final String email;

  @Override
  public Collection<SimpleGrantedAuthority> getAuthorities() {
    return this.authorities;
  }

  @Override
  public String getPassword() {
    return null;
  }

  @Override
  public String getUsername() {
    return this.username;
  }
}
