package com.bookstore.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
@Profile(value = {"local"})
public class SecurityConfig {

  private final JwtConverter converter;

  private static final String[] SWAGGER_RESOURCES =
      new String[] {"/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"};

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(
            csrf ->
                csrf
                    // The csrf token is injected in the cookie and only JavaScript from the same
                    // domain can access the cookie
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    // Allows Spring Security to expect CSRF tokens in the request headers
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
        .authorizeHttpRequests(
            authorizeRequests -> authorizeRequests.requestMatchers(SWAGGER_RESOURCES).permitAll())
        .authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().authenticated())
        .oauth2ResourceServer(
            oath2Configurer ->
                oath2Configurer.jwt(
                    jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(converter)));

    return http.build();
  }
}
