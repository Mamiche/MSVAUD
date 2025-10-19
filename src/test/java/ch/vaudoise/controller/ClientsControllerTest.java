package ch.vaudoise.controller;

import ch.vaudoise.controller.config.WebSecurityConfiguration;
import ch.vaudoise.domain.client.service.ClientsService;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Client;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientsController.class)
@Import(WebSecurityConfiguration.class)
class ClientsControllerTest {

    private static final String USER = "user";
    private static final String PASSWORD = "pass";
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ClientsService clientsService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getClientById_shouldReturnClient() throws Exception {
        //given
        String clientId = "123";
        ch.vaudoise.domain.client.model.Client domainClient = new ch.vaudoise.domain.client.model.Client();
        domainClient.setId(clientId);
        Mockito.when(clientsService.getClientNameById(clientId)).thenReturn(Optional.of(domainClient));

        //when-then
        mockMvc.perform(get("/v1/clients/" + clientId)
                        .with(httpBasic(USER, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(clientId));
    }

    @Test
    void createClient_shouldReturnCreatedClient() throws Exception {
        //given
        Client request = new Client()
                .type(Client.TypeEnum.PERSON)
                .name("Jean Dupont")
                .birthdate(LocalDate.of(1990, 5, 15))
                .phone("0612345678")
                .email("jean.dupont@email.com");
        ch.vaudoise.domain.client.model.Client domainClient = new ch.vaudoise.domain.client.model.Client();
        domainClient.setName("Jean Dupont"); // S'assurer que le mapper renverra ce champ
        given(clientsService.createClient(any(ch.vaudoise.domain.client.model.Client.class))).willReturn(domainClient);

        //when-then
        mockMvc.perform(post("/v1/clients")
                        .with(httpBasic(USER, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Jean Dupont"));
    }

    @Test
    void updateClient_shouldReturnUpdatedClient() throws Exception {
        //given
        String clientId = "123";
        Client request = new Client()
                .type(Client.TypeEnum.PERSON)
                .name("Jean Dupont")
                .birthdate(LocalDate.of(1990, 5, 15))
                .phone("0612345678")
                .email("jean.dupont@email.com");
        ch.vaudoise.domain.client.model.Client domainClient = new ch.vaudoise.domain.client.model.Client();
        domainClient.setName("Jean Dupont");
        Mockito.when(clientsService.updateClient(eq(clientId), any(ch.vaudoise.domain.client.model.Client.class))).thenReturn(domainClient);

        //when-then
        mockMvc.perform(put("/v1/clients/" + clientId)
                        .with(httpBasic(USER, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Jean Dupont"));
    }

    @Test
    void deleteClient_shouldReturnNoContent() throws Exception {
        //given
        String clientId = "123";
        Mockito.doNothing().when(clientsService).deleteClient(clientId);

        //when-then
        mockMvc.perform(delete("/v1/clients/" + clientId)
                        .with(httpBasic(USER, PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }
}