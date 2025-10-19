package ch.vaudoise.controller.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Classe de correspondance des propriétés du controlleur
 */
@ConfigurationProperties(value = "controller.basic-auth")
public record BasicAuthProperties(List<User> users) {
    public record User(String username, String password) {

    }
}
