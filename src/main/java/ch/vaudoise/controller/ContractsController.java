package ch.vaudoise.controller;

import ch.vaudoise.domain.contract.service.ContractsService;
import ch.vaudoise.msvaud.openapi.clientscontrcts.api.ContratsApi;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Contract;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.ContractsSumResponse;
import org.slf4j.Logger;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import static ch.vaudoise.controller.mapper.ContractMapper.CONTRACT_MAPPER;

@RestController
public class ContractsController implements ContratsApi {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(ContractsController.class);

    private final ContractsService contractsService;

    public ContractsController(ContractsService contractsService) {
        this.contractsService = contractsService;
    }

    @Override
    public ResponseEntity<Contract> createContractForClient(String clientId, Contract contractCreate) {
        logger.info("Requête reçue pour créer un contrat pour le client {} : {}", clientId, contractCreate);
        ch.vaudoise.domain.contract.model.Contract contract = contractsService.createContractForClient(clientId, CONTRACT_MAPPER.toDomainContract(contractCreate));
        logger.info("Contrat créé pour le client {} avec l'id {}", clientId, contract.getId());
        return ResponseEntity.status(201).body(CONTRACT_MAPPER.toContractResponse(contract));
    }

    @Override
    public ResponseEntity<Contract> updateContractById(String contactId, Contract contract) {
        logger.info("Requête reçue pour mettre à jour le contrat {} : {}", contactId, contract);
        ch.vaudoise.domain.contract.model.Contract updated = contractsService.update(contactId, CONTRACT_MAPPER.toDomainContract(contract));
        logger.info("Contrat {} mis à jour", contactId);
        return ResponseEntity.ok(CONTRACT_MAPPER.toContractResponse(updated));
    }

    @Override
    public ResponseEntity<ContractsSumResponse> getActiveContractsSumForClient(String clientId) {
        logger.info("Requête reçue pour calculer la somme des contrats actifs du client {}", clientId);
        double sum = contractsService.sumActiveContractsCostAmount(clientId);
        logger.info("Somme totale des contrats actifs pour le client {} : {}", clientId, sum);
        ContractsSumResponse response = new ContractsSumResponse();
        response.setTotalAmount(sum);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<Contract>> listActiveContractsForClient(
            @PathVariable("clientId") String clientId,
            @RequestParam(value = "updatedAfter", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate updatedAfter
    ) {
        logger.info("Requête reçue pour lister les contrats actifs du client {} après {}", clientId, updatedAfter);
        List<ch.vaudoise.domain.contract.model.Contract> domainContracts =
                contractsService.getActiveContracts(clientId, updatedAfter);
        logger.info("{} contrats actifs trouvés pour le client {}", domainContracts.size(), clientId);
        List<Contract> contracts = domainContracts.stream()
                .map(CONTRACT_MAPPER::toContractResponse)
                .toList();
        return ResponseEntity.ok(contracts);
    }
}