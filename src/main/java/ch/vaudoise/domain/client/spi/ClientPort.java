package ch.vaudoise.domain.client.spi;

import ch.vaudoise.domain.client.model.Client;

import java.util.Optional;

public interface ClientPort {

    Optional<Client> findById(String id);

    Client save(Client client);

    Client update(Client client);

    void deleteById(String id);
}