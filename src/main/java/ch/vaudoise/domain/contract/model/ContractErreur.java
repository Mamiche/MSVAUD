package ch.vaudoise.domain.contract.model;

public record ContractErreur(String code, String message) {
    public static final ContractErreur ERREUR_CONTRAT_INEXISTANT = new ContractErreur("V400", "Contrat non trouvé");
}
