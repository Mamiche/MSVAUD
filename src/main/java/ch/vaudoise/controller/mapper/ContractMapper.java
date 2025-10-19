package ch.vaudoise.controller.mapper;

import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Contract;


public class ContractMapper {
    public static final ContractMapper CONTRACT_MAPPER = new ContractMapper();

    public Contract toContractResponse(ch.vaudoise.domain.contract.model.Contract contract) {
        if (contract == null) {
            return null;
        }
        Contract response = new Contract();
        response.setId(contract.getId());
        response.setStartDate(contract.getStartDate());
        response.setEndDate(contract.getEndDate());
        response.setClientId(contract.getClientId());
        response.setCostAmount(contract.getCostAmount());
        return response;
    }

    public ch.vaudoise.domain.contract.model.Contract toDomainContract(Contract contract) {
        if (contract == null) {
            return null;
        }
        ch.vaudoise.domain.contract.model.Contract domainContract = new ch.vaudoise.domain.contract.model.Contract();
        domainContract.setId(contract.getId());
        domainContract.setStartDate(contract.getStartDate());
        domainContract.setEndDate(contract.getEndDate());
        domainContract.setClientId(contract.getClientId());
        domainContract.setCostAmount(contract.getCostAmount());
        return domainContract;
    }
}