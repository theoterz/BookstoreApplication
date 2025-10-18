package com.bookstore.security;

import java.util.Collection;
import java.util.Objects;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class BookstoreAuthentication extends AbstractAuthenticationToken {

  private final BookstoreUserDetails userDetails;

  public BookstoreAuthentication(
      String username,
      Collection<SimpleGrantedAuthority> authorities,
      String fullName,
      String email) {
    super(authorities);
    this.userDetails = new BookstoreUserDetails(username, authorities, fullName, email);

    this.setAuthenticated(true);
  }

  @Override
  public Object getCredentials() {
    return null;
  }

  @Override
  public BookstoreUserDetails getPrincipal() {
    return this.userDetails;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    final var that = (BookstoreAuthentication) o;
    return Objects.equals(this.userDetails, that.userDetails);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), this.userDetails);
  }
}
