package ch.vaudoise.domain.contract.exception;

import ch.vaudoise.domain.contract.model.ContractErreur;

public class ContractException extends RuntimeException {
    private final ContractErreur contractErreur;

    public ContractException(ContractErreur contractErreur) {
        super();
        this.contractErreur = contractErreur;
    }

    public ContractErreur getErreurDomaine() {
        return contractErreur;
    }
}

