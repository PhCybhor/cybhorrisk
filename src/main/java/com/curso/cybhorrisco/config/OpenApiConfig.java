package com.curso.cybhorrisco.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI cybhorRiscoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cybhor Risk API")
                        .description("API didática para cadastro de riscos, categorias, áreas "
                                + "responsáveis e ajustes de probabilidade.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Curso de Spring Boot 2026")))
                .externalDocs(new ExternalDocumentation()
                        .description("Repositório do projeto")
                        .url("https://github.com/PhCybhor/cybhorrisk"));
    }
}
