package com.bookstore.configuration;

import com.bookstore.security.BookstoreAuthentication;
import com.nimbusds.jose.shaded.gson.internal.LinkedTreeMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
  @Override
  public AbstractAuthenticationToken convert(final Jwt source) {

    Map<String, Object> claims = source.getClaims();

    try {
      String fullName = (String) getClaim(claims, "name");
      String email = (String) getClaim(claims, "email");
      List<SimpleGrantedAuthority> roles = getRoles(claims);
      String username = (String) getClaim(claims, "preferred_username");

      return new BookstoreAuthentication(username, roles, fullName, email);
    } catch (ClassCastException e) {
      throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
    }
  }

  private static List<SimpleGrantedAuthority> getRoles(final Map<String, Object> claims) {

    try {
      var resourceAccess = (LinkedTreeMap<?, ?>) getClaim(claims, "resource_access");
      var client = (LinkedTreeMap<?, ?>) resourceAccess.get("bookstore-client");
      var roleList = (ArrayList<?>) client.get("roles");

      return roleList.stream().map(role -> new SimpleGrantedAuthority(role.toString())).toList();
    } catch (ClassCastException e) {
      throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
    }
  }

  private static Object getClaim(final Map<String, Object> claims, final String name) {

    try {
      return Objects.requireNonNull(claims.get(name));
    } catch (NullPointerException e) {
      throw new OAuth2AuthenticationException(String.format("%s is missing", name));
    }
  }
}
