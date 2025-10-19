package ch.vaudoise.gateway;

import ch.vaudoise.domain.contract.model.Contract;
import ch.vaudoise.domain.contract.spi.ContractPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ContractRepository implements ContractPort {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Contract> contractRowMapper = new RowMapper<Contract>() {
        @Override
        public Contract mapRow(ResultSet rs, int rowNum) throws SQLException {
            Contract contract = new Contract();
            contract.setId(rs.getString("id"));
            contract.setClientId(rs.getString("client_id"));
            contract.setStartDate(rs.getObject("start_date", LocalDate.class));
            contract.setEndDate(rs.getObject("end_date", LocalDate.class));
            contract.setCostAmount(rs.getDouble("cost_amount"));
            contract.setUpdateDate(rs.getObject("update_date", LocalDate.class));
            return contract;
        }
    };

    public ContractRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Contract save(Contract contract) {
        String sql = "INSERT INTO contract (id, client_id, start_date, end_date, cost_amount, update_date) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                contract.getId(),
                contract.getClientId(),
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getCostAmount(),
                LocalDate.now()
        );
        return contract;
    }

    @Override
    public Contract update(Contract contract) {
        String sql = "UPDATE contract SET cost_amount = ?, update_date = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                contract.getCostAmount(),
                LocalDateTime.now(),
                contract.getId()
        );
        return contract;
    }

    // src/main/java/ch/vaudoise/gateway/ContractRepository.java
    @Override
    public Optional<Contract> findContractById(String contractId) {
        String sql = "SELECT * FROM contract WHERE id = ?";
        List<Contract> results = jdbcTemplate.query(sql, contractRowMapper, contractId);
        if (results.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }

    @Override
    public List<Contract> findActiveByClientId(String clientId, LocalDate updatedAfter) {
        String sql;
        Object[] params;
        if (updatedAfter != null) {
            sql = "SELECT * FROM contract WHERE client_id = ? AND (end_date IS NULL OR end_date > ?) AND update_date > ?";
            params = new Object[]{clientId, LocalDate.now(), updatedAfter};
        } else {
            sql = "SELECT * FROM contract WHERE client_id = ? AND (end_date IS NULL OR end_date > ?)";
            params = new Object[]{clientId, LocalDate.now()};
        }
        return jdbcTemplate.query(sql, contractRowMapper, params);
    }

    @Override
    public double sumActiveContractsCostAmount(String clientId) {
        String sql = "SELECT COALESCE(SUM(cost_amount), 0) FROM contract WHERE client_id = ? AND (end_date IS NULL OR end_date > ?)";
        Double sum = jdbcTemplate.queryForObject(sql, Double.class, clientId, LocalDate.now());
        return sum != null ? sum : 0.0;
    }
}