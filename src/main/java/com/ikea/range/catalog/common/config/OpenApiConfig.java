package com.ikea.range.catalog.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IKEA Range Catalog API")
                        .description("REST API for managing the IKEA product range catalog.")
                        .version("v1")
                        .contact(new Contact()
                                .name("Range Catalog Team")
                                .email("range-catalog@ikea.com"))
                        .license(new License()
                                .name("Proprietary")));
    }
}
