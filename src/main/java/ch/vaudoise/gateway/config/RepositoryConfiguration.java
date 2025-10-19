package ch.vaudoise.gateway.config;


import ch.vaudoise.gateway.ClientRepository;
import ch.vaudoise.gateway.ContractRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Injections des classes Repository
 */
@Configuration
public class RepositoryConfiguration {

    @Bean
    public ClientRepository clientRepository(JdbcTemplate jdbcTemplate) {
        return new ClientRepository(jdbcTemplate);
    }

    @Bean
    public ContractRepository contractRepository(JdbcTemplate jdbcTemplate) {
        return new ContractRepository(jdbcTemplate);
    }
}