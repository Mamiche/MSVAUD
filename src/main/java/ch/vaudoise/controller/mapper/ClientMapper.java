package ch.vaudoise.controller.mapper;

import ch.vaudoise.domain.client.model.ClientType;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Client;

public class ClientMapper {
    public static final ClientMapper CLIENT_MAPPER = new ClientMapper();

    public Client toClientResponse(ch.vaudoise.domain.client.model.Client client) {
        if (client == null) {
            return null;
        }
        Client response = new Client();
        response.setId(client.getId());
        response.setType(ClientType.PERSON.equals(client.getType()) ? Client.TypeEnum.PERSON : Client.TypeEnum.COMPANY);
        response.setName(client.getName());
        response.setBirthdate(client.getBirthdate());
        response.setCompanyIdentifier(client.getCompanyIdentifier());
        response.setPhone(client.getPhone());
        response.setEmail(client.getEmail());
        return response;
    }

    public ch.vaudoise.domain.client.model.Client toDomainClient(Client client) {
        if (client == null) {
            return null;
        }
        ch.vaudoise.domain.client.model.Client domainClient = new ch.vaudoise.domain.client.model.Client();
        domainClient.setId(client.getId());
        domainClient.setType(Client.TypeEnum.PERSON.equals(client.getType()) ? ClientType.PERSON : ClientType.COMPANY);
        domainClient.setName(client.getName());
        domainClient.setBirthdate(client.getBirthdate());
        domainClient.setCompanyIdentifier(client.getCompanyIdentifier());
        domainClient.setPhone(client.getPhone());
        domainClient.setEmail(client.getEmail());
        return domainClient;
    }
}