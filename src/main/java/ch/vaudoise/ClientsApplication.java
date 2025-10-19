package ch.vaudoise;


import ch.vaudoise.controller.config.BasicAuthProperties;
import ch.vaudoise.controller.config.OpenApi3Properties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        BasicAuthProperties.class, OpenApi3Properties.class})
public class ClientsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientsApplication.class, args);
    }

}