package ch.vaudoise.domain.contract.service;

import ch.vaudoise.domain.contract.exception.ContractException;
import ch.vaudoise.domain.contract.model.Contract;
import ch.vaudoise.domain.contract.model.ContractErreur;
import ch.vaudoise.domain.contract.spi.ContractPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContractsService {
    private static final Logger logger = LoggerFactory.getLogger(ContractsService.class);
    private final ContractPort contractPort;

    public ContractsService(ContractPort contractPort) {
        this.contractPort = contractPort;
    }


    public Contract createContractForClient(String clientId, Contract contractCreate) {
        logger.info("Création d'un contrat pour le client {}", clientId);
        contractCreate.setClientId(clientId);
        if (contractCreate.getStartDate() == null) {
            contractCreate.setStartDate(LocalDate.now());
        }
        return contractPort.save(contractCreate);
    }

    public Contract update(String contractId, Contract domainContract) {
        contractPort.findContractById(contractId)
                .orElseThrow(() -> new ContractException(ContractErreur.ERREUR_CONTRAT_INEXISTANT) {
                });
        domainContract.setId(contractId);
        domainContract.setUpdateDate(LocalDate.now());
        return contractPort.update(domainContract);
    }


    public List<Contract> getActiveContracts(String clientId, LocalDate updatedAfter) {
        return contractPort.findActiveByClientId(clientId, updatedAfter);
    }

    public double sumActiveContractsCostAmount(String clientId) {
        List<Contract> all = contractPort.findActiveByClientId(clientId, null);
        return all.stream()
                .mapToDouble(Contract::getCostAmount)
                .sum();
    }
}