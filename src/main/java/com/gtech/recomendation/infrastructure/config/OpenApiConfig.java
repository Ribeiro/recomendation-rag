package com.gtech.recomendation.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI recomendationOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Recomendation RAG API")
                        .description("Motor de recomendacao (RAG) generico para produtos ou servicos, "
                                + "baseado em Spring AI + pgvector.")
                        .version("v0.0.1")
                        .license(new License().name("Uso interno")));
    }
}