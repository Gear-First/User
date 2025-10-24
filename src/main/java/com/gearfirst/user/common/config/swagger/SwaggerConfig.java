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

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        Server server = new Server();
        server.setUrl("/");

        Components components = new Components()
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

        // Add global Bearer security so the Authorize button appears
        api.addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));

        return api;
    }
}
