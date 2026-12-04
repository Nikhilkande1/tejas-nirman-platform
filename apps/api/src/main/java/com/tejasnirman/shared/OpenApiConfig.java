package com.tejasnirman.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI tejasNirmanOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tejas Nirman Enterprise Platform API")
                        .version("v1")
                        .description("Multi-tenant B2B construction procurement, project execution, and parametric 3D design API"));
    }
}
