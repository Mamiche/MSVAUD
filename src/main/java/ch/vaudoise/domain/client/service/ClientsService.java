package ch.vaudoise.domain.client.service;

import ch.vaudoise.domain.client.exception.ClientException;
import ch.vaudoise.domain.client.model.Client;
import ch.vaudoise.domain.client.model.ClientErreur;
import ch.vaudoise.domain.client.spi.ClientPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClientsService {
    private static final Logger logger = LoggerFactory.getLogger(ClientsService.class);
    private final ClientPort clientPort;

    public ClientsService(ClientPort clientPort) {
        this.clientPort = clientPort;
    }

    public Optional<Client> getClientNameById(String clientId) {
        logger.info("Recherche du client avec l'ID : {}", clientId);
        return clientPort.findById(clientId);
    }

    public Client createClient(Client client) {
        logger.info("Création d'un nouveau client : {}", client);
        if (!client.estValide()) {
            logger.warn("Données client non cohérentes lors de la création : {}", client);
            throw new ClientException(ClientErreur.ERREUR_DONNEES_NON_COHERENTES);
        }
        return clientPort.save(client);
    }

    public Client updateClient(String clientId, Client client) {
        logger.info("Mise à jour du client avec l'ID : {}", clientId);
        if (!client.estNomEmailTelephoneValide()) {
            logger.warn("Données client non cohérentes lors de la mise à jour : {}", client);
            throw new ClientException(ClientErreur.ERREUR_DONNEES_NON_COHERENTES);
        }
        return clientPort.update(client);
    }

    public void deleteClient(String clientId) {
        logger.info("Suppression du client avec l'ID : {}", clientId);
        clientPort.deleteById(clientId);
    }
}