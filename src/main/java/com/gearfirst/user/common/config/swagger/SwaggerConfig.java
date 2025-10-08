package com.gearfirst.user.common.config.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String COOKIE_AUTH = "cookieAuth";
    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        Server server = new Server();
        server.setUrl("/");

        Components components = new Components()
                // Session login via JSESSIONID cookie (login at /login form)
                .addSecuritySchemes(COOKIE_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .name("JSESSIONID")
                        .description("Session cookie set after logging in at /login"))
                // JWT Bearer for /api/** endpoints
                .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Provide a JWT (Bearer) token for API access"));

        // By default, document both schemes; endpoints can pick one. Global requirement is optional.
        OpenAPI api = new OpenAPI()
                .components(components)
                .info(new Info()
                        .title("Gearfirst-User")
                        .description("Gearfirst UserService REST API Document")
                        .version("1.0.0"))
                .addServersItem(server);

        // Add global security so the Authorize button appears; requests will include whichever is provided
        api.addSecurityItem(new SecurityRequirement().addList(COOKIE_AUTH))
           .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));

        return api;
    }
}
