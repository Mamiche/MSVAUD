package ch.vaudoise.controller;

import ch.vaudoise.controller.config.WebSecurityConfiguration;
import ch.vaudoise.domain.contract.service.ContractsService;
import ch.vaudoise.msvaud.openapi.clientscontrcts.model.Contract;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContractsController.class)
@Import(WebSecurityConfiguration.class)
class ContractsControllerTest {

    private static final String USER = "user";
    private static final String PASSWORD = "pass";
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ContractsService contractsService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createContractForClient_shouldReturnCreatedContract() throws Exception {
        // given
        String clientId = "123";
        Contract request = new Contract();
        ch.vaudoise.domain.contract.model.Contract domainContract = new ch.vaudoise.domain.contract.model.Contract();
        domainContract.setId("c1");
        given(contractsService.createContractForClient(eq(clientId), any())).willReturn(domainContract);

        // when
        var result = mockMvc.perform(post("/v1/clients/" + clientId + "/contracts")
                .with(httpBasic(USER, PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // then
        result.andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("c1"));
    }

    @Test
    void updateContractById_shouldReturnUpdatedContract() throws Exception {
        // given
        String contractId = "c1";
        Contract request = new Contract();
        ch.vaudoise.domain.contract.model.Contract domainContract = new ch.vaudoise.domain.contract.model.Contract();
        domainContract.setId(contractId);
        domainContract.setCostAmount(1200.0);
        given(contractsService.update(eq(contractId), any())).willReturn(domainContract);

        // when
        var result = mockMvc.perform(put("/v1/contracts/" + contractId)
                .with(httpBasic(USER, PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.costAmount").value("1200.0"));
    }

    @Test
    void getActiveContractsSumForClient_shouldReturnSum() throws Exception {
        // given
        String clientId = "123";
        given(contractsService.sumActiveContractsCostAmount(clientId)).willReturn(1500.0);

        // when
        var result = mockMvc.perform(get("/v1/clients/" + clientId + "/contracts/sum")
                .with(httpBasic(USER, PASSWORD)));

        // then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalAmount").value(1500.0));
    }

    @Test
    void listActiveContractsForClient_shouldReturnContracts() throws Exception {
        // given
        String clientId = "123";
        ch.vaudoise.domain.contract.model.Contract domainContract = new ch.vaudoise.domain.contract.model.Contract();
        domainContract.setId("c1");
        given(contractsService.getActiveContracts(eq(clientId), any())).willReturn(List.of(domainContract));

        // when
        var result = mockMvc.perform(get("/v1/clients/" + clientId + "/contracts")
                .with(httpBasic(USER, PASSWORD)));

        // then
        result.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value("c1"));
    }
}