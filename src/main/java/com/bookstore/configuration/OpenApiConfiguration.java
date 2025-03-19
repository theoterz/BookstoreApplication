package com.bookstore.configuration;

import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration
{
    @Value("${com.bookstore.swagger.api.information.tokenUrl}")
    private String tokenUrl;

    @Value("${com.bookstore.swagger.api.information.authorizationUrl}")
    private String authorizationUrl;

    @Value("${com.bookstore.swagger.api.information.title}")
    private String title;

    @Value("${com.bookstore.swagger.api.information.version}")
    private String version;

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .version(version))
                .components(new Components()
                        .addSecuritySchemes(
                                SecurityScheme.Type.OAUTH2.toString(),
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.OAUTH2)
                                        .flows(new OAuthFlows()
                                                .password(new OAuthFlow()
                                                        .authorizationUrl(authorizationUrl)
                                                        .tokenUrl(tokenUrl)))
                        ))
                .addServersItem(new Server().url("/"));
    }
}
