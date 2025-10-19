package ch.vaudoise.domain.client.model;

public record ClientErreur(String code, String message) {
    public static final ClientErreur ERREUR_DONNEES_NON_COHERENTES = new ClientErreur("V400", "Données non cohérentes");
}
