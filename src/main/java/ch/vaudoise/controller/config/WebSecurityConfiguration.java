package ch.vaudoise.controller.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;


/**
 * Classe de configuration de la sécurité
 */
@Configuration
@EnableWebSecurity
public class WebSecurityConfiguration {

    private final BasicAuthProperties basicAuthProperties;

    public WebSecurityConfiguration(BasicAuthProperties basicAuthProperties) {
        this.basicAuthProperties = basicAuthProperties;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        String[] cheminsAuthorises = {"/", "/health", "/metrics/**", "/swagger*/**", "/webjars/**", "/v1/v3/api-docs/**"};
        return http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers(cheminsAuthorises).permitAll()
                                .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        var userDetailmanager = new InMemoryUserDetailsManager();
        basicAuthProperties.users().stream()
                .map(user -> User.withUsername(user.username())
                        .password(passwordEncoder.encode(user.password()))
                        .roles("USER")
                        .build()
                )
                .forEach(userDetailmanager::createUser);
        return userDetailmanager;
    }

    @Bean
    public PasswordEncoder encoder() {
        return new BCryptPasswordEncoder(4);
    }

}