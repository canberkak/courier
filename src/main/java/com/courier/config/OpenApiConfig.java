package com.courier.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Courier Tracking API")
                        .description("RESTful API for tracking courier locations and calculating distances. " +
                                "Logs store entrances when couriers enter within 100 meters of Migros stores.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Canberk")
                                .email("canberk.ak96@gmail.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
