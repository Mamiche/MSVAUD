package ch.vaudoise.domain.client.exception;

import ch.vaudoise.domain.client.model.ClientErreur;

public class ClientException extends RuntimeException {
    private final ClientErreur clientErreur;

    public ClientException(ClientErreur clientErreur) {
        super();
        this.clientErreur = clientErreur;
    }

    public ClientErreur getErreurDomaine() {
        return clientErreur;
    }
}

