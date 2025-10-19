package ch.vaudoise.domain.contract.spi;

import ch.vaudoise.domain.contract.model.Contract;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContractPort {
    Contract save(Contract contract);

    Optional<Contract> findContractById(String contractId);

    Contract update(Contract contract);

    List<Contract> findActiveByClientId(String clientId, LocalDate updatedAfter);

    double sumActiveContractsCostAmount(String clientId);
}