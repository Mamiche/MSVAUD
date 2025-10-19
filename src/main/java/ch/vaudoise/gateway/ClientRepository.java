package ch.vaudoise.gateway;

import ch.vaudoise.domain.client.model.Client;
import ch.vaudoise.domain.client.model.ClientType;
import ch.vaudoise.domain.client.spi.ClientPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ClientRepository implements ClientPort {

    private final JdbcTemplate jdbcTemplate;
    private RowMapper<Client> clientRowMapper = new RowMapper<Client>() {
        @Override
        public Client mapRow(ResultSet rs, int rowNum) throws SQLException {
            Client client = new Client();
            client.setId(rs.getString("id"));
            client.setType(ClientType.PERSON.getValue().equals(rs.getString("type")) ? ClientType.PERSON : ClientType.COMPANY);
            client.setName(rs.getString("name"));
            client.setPhone(rs.getString("phone"));
            client.setEmail(rs.getString("email"));
            client.setBirthdate(rs.getObject("birthdate") != null ? rs.getDate("birthdate").toLocalDate() : null);
            client.setCompanyIdentifier(rs.getString("company_identifier"));
            return client;
        }
    };

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Client> findById(String id) {
        String sql = "SELECT * FROM client WHERE id = ?";
        return jdbcTemplate.query(sql, clientRowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public Client save(Client client) {
        String sql = "INSERT INTO client (id, type, name, phone, email, birthdate, company_identifier) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                client.getId(),
                client.getType().getValue(),
                client.getName(),
                client.getPhone(),
                client.getEmail(),
                client.getBirthdate(),
                client.getCompanyIdentifier()
        );
        return client;
    }

    @Override
    public Client update(Client client) {
        String sql = "UPDATE client SET name = ?, phone = ?, email = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                client.getName(),
                client.getPhone(),
                client.getEmail(),
                client.getId()
        );
        return client;
    }

    @Override
    public void deleteById(String id) {
        // Met à jour la date de fin des contrats avant suppression
        String updateContracts = "UPDATE contract SET end_date = CURRENT_DATE WHERE client_id = ?";
        jdbcTemplate.update(updateContracts, id);

        String deleteClient = "DELETE FROM client WHERE id = ?";
        jdbcTemplate.update(deleteClient, id);
    }
}