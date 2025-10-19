package ch.vaudoise.domain.client;

import ch.vaudoise.domain.client.exception.ClientException;
import ch.vaudoise.domain.client.model.Client;
import ch.vaudoise.domain.client.model.ClientErreur;
import ch.vaudoise.domain.client.model.ClientType;
import ch.vaudoise.domain.client.service.ClientsService;
import ch.vaudoise.domain.client.spi.ClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientsServiceTest {

    private ClientPort clientPort;
    private ClientsService clientsService;


    @BeforeEach
    void setUp() {
        clientPort = mock(ClientPort.class);
        clientsService = new ClientsService(clientPort);
    }

    @Test
    void getClientNameById_shouldReturnClient() {
        // given
        Client client = mock(Client.class);
        when(clientPort.findById("1")).thenReturn(Optional.of(client));

        // when
        Optional<Client> result = clientsService.getClientNameById("1");

        // then
        assertTrue(result.isPresent());
        assertEquals(client, result.get());
    }

    @Test
    void createClient_shouldSaveClientWhenValid() {
        // given
        Client client = mock(Client.class);
        when(client.estValide()).thenReturn(true);
        when(clientPort.save(client)).thenReturn(client);

        // when
        Client result = clientsService.createClient(client);

        // then
        assertEquals(client, result);
        verify(clientPort).save(client);
    }

    @ParameterizedTest
    @MethodSource("clientsIncoherents")
    void createClient_shouldThrowExceptionForIncoherentClients(Client client) {
        // given (client incohérent fourni par le provider)

        // when & then
        assertThrows(ClientException.class, () -> clientsService.createClient(client));
    }

    @Test
    void createClient_shouldThrowExceptionWhenInvalid() {
        // given
        Client client = mock(Client.class);
        when(client.estValide()).thenReturn(false);

        // when
        ClientException ex = assertThrows(ClientException.class, () -> clientsService.createClient(client));

        // then
        assertEquals(ClientErreur.ERREUR_DONNEES_NON_COHERENTES, ex.getErreurDomaine());
    }

    @Test
    void updateClient_shouldUpdateWhenValid() {
        // given
        Client client = mock(Client.class);
        when(client.estNomEmailTelephoneValide()).thenReturn(true);
        when(clientPort.update(client)).thenReturn(client);

        // when
        Client result = clientsService.updateClient("1", client);

        // then
        assertEquals(client, result);
        verify(clientPort).update(client);
    }

    @Test
    void updateClient_shouldThrowExceptionWhenInvalid() {
        // given
        Client client = mock(Client.class);
        when(client.estNomEmailTelephoneValide()).thenReturn(false);

        // when
        ClientException ex = assertThrows(ClientException.class, () -> clientsService.updateClient("1", client));

        // then
        assertEquals(ClientErreur.ERREUR_DONNEES_NON_COHERENTES, ex.getErreurDomaine());
    }

    @Test
    void deleteClient_shouldCallDeleteById() {
        // given

        // when
        clientsService.deleteClient("1");

        // then
        verify(clientPort).deleteById("1");
    }

    static Stream<Client> clientsIncoherents() {
        Client client1 = new Client();
        client1.setType(ClientType.PERSON);
        client1.setName(""); // nom vide
        client1.setEmail("test@mail.com");
        client1.setPhone("+41791234567");
        client1.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client2 = new Client();
        client2.setType(ClientType.PERSON);
        client2.setName("Jean");
        client2.setEmail("invalid-email"); // email invalide
        client2.setPhone("+41791234567");
        client2.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client3 = new Client();
        client3.setType(ClientType.PERSON);
        client3.setName("Jean");
        client3.setEmail("test@mail.com");
        client3.setPhone("123"); // téléphone invalide
        client3.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client4 = new Client();
        client4.setType(ClientType.PERSON);
        client4.setName("Jean");
        client4.setEmail("test@mail.com");
        client4.setPhone("+41791234567");
        client4.setBirthdate(LocalDate.now().plusDays(1)); // date future

        Client client5 = new Client();
        client5.setType(ClientType.COMPANY);
        client5.setName("Société");
        client5.setEmail("societe@mail.com");
        client5.setPhone("+41791234567");
        client5.setCompanyIdentifier(""); // identifiant société manquant

        Client client6 = new Client();
        client6.setType(null); // type null
        client6.setName("Jean");
        client6.setEmail("test@mail.com");
        client6.setPhone("+41791234567");
        client6.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client7 = new Client();
        client7.setType(ClientType.PERSON);
        client7.setName("Jean");
        client7.setEmail(null); // email null
        client7.setPhone("+41791234567");
        client7.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client8 = new Client();
        client8.setType(ClientType.PERSON);
        client8.setName("Jean");
        client8.setEmail("test@mail.com");
        client8.setPhone(null); // téléphone null
        client8.setBirthdate(LocalDate.of(1990, 1, 1));

        Client client9 = new Client();
        client9.setType(ClientType.PERSON);
        client9.setName("Jean");
        client9.setEmail("test@mail.com");
        client9.setPhone("+41791234567");
        client9.setBirthdate(null); // birthdate null pour PERSON

        Client client10 = new Client();
        client10.setType(ClientType.COMPANY);
        client10.setName("Société");
        client10.setEmail("societe@mail.com");
        client10.setPhone("+41791234567");
        client10.setCompanyIdentifier(null); // identifiant société null

        return Stream.of(client1, client2, client3, client4, client5, client6, client7, client8, client9, client10);
    }
}