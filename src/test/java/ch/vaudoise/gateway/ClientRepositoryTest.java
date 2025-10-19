package ch.vaudoise.gateway;

import ch.vaudoise.domain.client.model.Client;
import ch.vaudoise.domain.client.model.ClientType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

class ClientRepositoryTest {

    private final JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
    private final ClientRepository clientRepository = new ClientRepository(jdbcTemplate);

    @Test
    void should_find_client_by_id() {
        //given
        Client client = new Client();
        client.setId("id-1");
        Mockito.when(jdbcTemplate.query(anyString(), any(RowMapper.class), anyString()))
                .thenReturn(java.util.List.of(client));
        //when
        Optional<Client> result = clientRepository.findById("id-1");

        //Then
        assertTrue(result.isPresent());
        assertEquals("id-1", result.get().getId());
    }

    @Test
    void should_save_client() {
        //given
        Client client = new Client();
        client.setId("id-2");
        client.setType(ClientType.PERSON);
        client.setName("Test");
        client.setPhone("123");
        client.setEmail("test@email.com");
        client.setBirthdate(LocalDate.of(2000, 1, 1));
        client.setCompanyIdentifier(null);

        Mockito.when(jdbcTemplate.update(anyString(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(1);
        //when
        Client saved = clientRepository.save(client);

        //then
        assertEquals("id-2", saved.getId());
    }

    @Test
    void should_update_client() {
        //given
        Client client = new Client();
        client.setId("id-3");
        client.setName("Updated");
        client.setPhone("456");
        client.setEmail("updated@email.com");

        Mockito.when(jdbcTemplate.update(anyString(), any(), any(), any(), any()))
                .thenReturn(1);
        //when
        Client updated = clientRepository.update(client);

        //then
        assertEquals("id-3", updated.getId());
    }

    @Test
    void should_delete_client_by_id() {
        Mockito.when(jdbcTemplate.update(anyString(), Optional.ofNullable(any())))
                .thenReturn(1);

        assertDoesNotThrow(() -> clientRepository.deleteById("id-4"));
    }
}