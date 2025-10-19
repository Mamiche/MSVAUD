package ch.vaudoise.domain.contract;

import ch.vaudoise.domain.contract.model.Contract;
import ch.vaudoise.domain.contract.service.ContractsService;
import ch.vaudoise.domain.contract.spi.ContractPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContractsServiceTest {

    private ContractPort contractRepository;
    private ContractsService contractService;


    @BeforeEach
    void setUp() {
        contractRepository = mock(ContractPort.class);
        contractService = new ContractsService(contractRepository);
    }

    @Test
    void should_return_contracts_by_client_id() {
        // given
        String clientId = "client1";
        Contract contract = new Contract();
        contract.setId("c1");
        contract.setClientId(clientId);
        when(contractRepository.findActiveByClientId(eq(clientId), any()))
                .thenReturn(Collections.singletonList(contract));

        // when
        List<Contract> result = contractService.getActiveContracts(clientId, null);

        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("c1", result.get(0).getId());
        verify(contractRepository).findActiveByClientId(eq(clientId), isNull());
    }

    @Test
    void should_return_empty_list_if_no_contracts() {
        // given
        String clientId = "client2";
        when(contractRepository.findActiveByClientId(eq(clientId), any()))
                .thenReturn(Collections.emptyList());

        // when
        List<Contract> result = contractService.getActiveContracts(clientId, null);

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void should_sum_active_contracts_cost_amount() {
        // given
        String clientId = "client1";
        Contract c1 = new Contract();
        c1.setCostAmount(100.0);
        Contract c2 = new Contract();
        c2.setCostAmount(200.0);
        when(contractRepository.findActiveByClientId(clientId, null))
                .thenReturn(List.of(c1, c2));

        // when
        double sum = contractService.sumActiveContractsCostAmount(clientId);

        // then
        assertEquals(300.0, sum);
        verify(contractRepository, times(1)).findActiveByClientId(clientId, null);
    }


    @Test
    void should_create_contract_for_client_with_start_date() {
        // given
        String clientId = "client1";
        Contract contract = new Contract();
        contract.setStartDate(LocalDate.of(2024, 6, 1));
        when(contractRepository.save(any(Contract.class))).thenReturn(contract);

        // when
        Contract result = contractService.createContractForClient(clientId, contract);

        // then
        assertEquals(clientId, result.getClientId());
        assertEquals(LocalDate.of(2024, 6, 1), result.getStartDate());
        verify(contractRepository).save(contract);
    }

    @Test
    void should_create_contract_for_client_without_start_date_sets_today() {
        // given
        String clientId = "client2";
        Contract contract = new Contract();
        when(contractRepository.save(any(Contract.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Contract result = contractService.createContractForClient(clientId, contract);

        // then
        assertEquals(clientId, result.getClientId());
        assertEquals(LocalDate.now(), result.getStartDate());
        verify(contractRepository).save(contract);
    }

    @Test
    void should_update_contract_sets_id_and_update_date() {
        // given
        String contractId = "c123";
        Contract contract = new Contract();
        when(contractRepository.findContractById(contractId)).thenReturn(java.util.Optional.of(new Contract()));
        when(contractRepository.update(any(Contract.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Contract result = contractService.update(contractId, contract);

        // then
        assertEquals(contractId, result.getId());
        assertEquals(LocalDate.now(), result.getUpdateDate());
        verify(contractRepository).findContractById(contractId);
        verify(contractRepository).update(contract);
    }

    @Test
    void should_throw_exception_when_contract_not_found_on_update() {
        // given
        String contractId = "notfound";
        Contract contract = new Contract();
        when(contractRepository.findContractById(contractId)).thenReturn(java.util.Optional.empty());

        // when / then
        assertThrows(
                ch.vaudoise.domain.contract.exception.ContractException.class,
                () -> contractService.update(contractId, contract)
        );
        verify(contractRepository).findContractById(contractId);
        verify(contractRepository, never()).update(any());
    }
}