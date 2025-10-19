package ch.vaudoise.controller.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("openapi.info")
public record OpenApi3Properties(String title, String description, String version, String name, String email) {
}
