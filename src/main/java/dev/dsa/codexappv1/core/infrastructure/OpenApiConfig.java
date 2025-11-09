package dev.dsa.codexappv1.core.infrastructure;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI codexOpenApi() {
        return new OpenAPI()
                .info(new Info().title("codexAppV1 API")
                        .description("RBAC-enabled admin and customer management APIs")
                        .version("0.0.1")
                        .contact(new Contact().name("codexAppV1 Team").email("support@example.com"))
                        .license(new License().name("Apache 2.0")));
    }
}
