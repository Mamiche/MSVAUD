package ch.vaudoise.controller.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApi3Configuration {

    private OpenApi3Properties openApi3Properties;

    public OpenApi3Configuration(OpenApi3Properties openApi3Properties) {
        this.openApi3Properties = openApi3Properties;
    }

    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title(openApi3Properties.title())
                        .description(openApi3Properties.description())
                        .version(openApi3Properties.version())
                        .contact(new Contact().name(openApi3Properties.name()).email(openApi3Properties.email())));
    }
}
