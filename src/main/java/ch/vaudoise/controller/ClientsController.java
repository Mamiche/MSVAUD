package ch.vaudoise.controller;

import ch.vaudoise.domain.client.service.ClientsService;
import ch.vaudoise.msvaud.openapi.clientscontrcts.api.ClientsApi;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Client;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

import static ch.vaudoise.controller.mapper.ClientMapper.CLIENT_MAPPER;

@RestController
public class ClientsController implements ClientsApi {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ClientsController.class);

    private final ClientsService clientsService;

    public ClientsController(ClientsService clientsService) {
        this.clientsService = clientsService;
    }

    @Override
    public ResponseEntity<Client> getClientById(String clientId) {
        logger.info("Requête reçue pour récupérer le client avec l'id : {}", clientId);
        Optional<ch.vaudoise.domain.client.model.Client> client = clientsService.getClientNameById(clientId);
        return client
                .map(c -> ResponseEntity.ok(CLIENT_MAPPER.toClientResponse(c)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Client> createClient(Client createClientRequest) {
        logger.info("Requête reçue pour créer un client : {}", createClientRequest);
        ch.vaudoise.domain.client.model.Client created = clientsService.createClient(CLIENT_MAPPER.toDomainClient(createClientRequest));
        Client clientResponse = CLIENT_MAPPER.toClientResponse(created);
        return ResponseEntity.ok(clientResponse);
    }

    @Override
    public ResponseEntity<Client> updateClient(String clientId, Client updateClientRequest) {
        logger.info("Requête reçue pour mettre à jour le client {} : {}", clientId, updateClientRequest);
        ch.vaudoise.domain.client.model.Client updated = clientsService.updateClient(clientId, CLIENT_MAPPER.toDomainClient(updateClientRequest));
        Client clientResponse = CLIENT_MAPPER.toClientResponse(updated);
        return ResponseEntity.ok(clientResponse);
    }

    @Override
    public ResponseEntity<Void> deleteClient(String clientId) {
        logger.info("Requête reçue pour supprimer le client avec l'id : {}", clientId);
        clientsService.deleteClient(clientId);
        return ResponseEntity.noContent().build();
    }
}