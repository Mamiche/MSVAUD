package ch.vaudoise.gateway;

import ch.vaudoise.domain.contract.model.Contract;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class ContractRepositoryTest {
    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final ContractRepository contractRepository = new ContractRepository(jdbcTemplate);

    @Test
    void should_save_contract() {
        // given
        Contract contract = new Contract();
        contract.setId("123");
        contract.setClientId("456");
        contract.setStartDate(LocalDate.of(2024, 6, 1));
        contract.setEndDate(LocalDate.of(2025, 6, 1));
        contract.setCostAmount(1000.0);

        // when
        contractRepository.save(contract);

        // then
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(jdbcTemplate).update(anyString(), captor.capture(), captor.capture(), captor.capture(), captor.capture(), captor.capture(), captor.capture());

        assertEquals("123", captor.getAllValues().get(0));
        assertEquals("456", captor.getAllValues().get(1));
        assertEquals(LocalDate.of(2024, 6, 1), captor.getAllValues().get(2));
        assertEquals(LocalDate.of(2025, 6, 1), captor.getAllValues().get(3));
        assertEquals(1000.0, captor.getAllValues().get(4));
        assertNotNull(captor.getAllValues().get(5));
    }

    @Test
    void should_update_cost_amount_and_update_date() {
        // given
        Contract contract = new Contract();
        contract.setId("id1");
        contract.setCostAmount(500.0);

        // when
        contractRepository.update(contract);

        // then
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(jdbcTemplate).update(anyString(), captor.capture(), captor.capture(), captor.capture());

        assertEquals(500.0, captor.getAllValues().get(0));
        assertNotNull(captor.getAllValues().get(1));
        assertEquals("id1", captor.getAllValues().get(2));
    }

    @Test
    void should_find_active_by_client_id_with_update_after() {
        // given
        LocalDate updatedAfter = LocalDate.of(2024, 6, 1);
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any()))
                .thenReturn(Collections.emptyList());

        // when
        List<Contract> result = contractRepository.findActiveByClientId("client1", updatedAfter);

        // then
        assertNotNull(result);
        verify(jdbcTemplate).query(
                contains("update_date > ?"),
                any(RowMapper.class),
                eq("client1"),
                any(LocalDate.class),
                eq(updatedAfter)
        );
    }

    @Test
    void should_find_active_by_client_id_without_update_after() {
        // given
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any()))
                .thenReturn(Collections.emptyList());

        // when
        List<Contract> result = contractRepository.findActiveByClientId("client1", null);

        // then
        assertNotNull(result);
        verify(jdbcTemplate).query(
                contains("end_date > ?"),
                any(RowMapper.class),
                any(),
                any()
        );
    }

    @Test
    void should_sum_active_contracts_cost_amount() {
        // given
        when(jdbcTemplate.queryForObject(anyString(), eq(Double.class), any(), any()))
                .thenReturn(1234.5);

        // when
        double sum = contractRepository.sumActiveContractsCostAmount("client1");

        // then
        assertEquals(1234.5, sum);
    }

    @Test
    void should_return_zero_if_sum_is_null() {
        // given
        when(jdbcTemplate.queryForObject(anyString(), eq(Double.class), any(), any()))
                .thenReturn(null);

        // when
        double sum = contractRepository.sumActiveContractsCostAmount("client1");

        // then
        assertEquals(0.0, sum);
    }
}