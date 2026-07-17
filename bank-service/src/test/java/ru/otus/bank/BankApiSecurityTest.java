package ru.otus.bank;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class BankApiSecurityTest extends AbstractIntegrationTest {

    @Test
    void shouldRejectRequestWithoutInternalToken() throws Exception {
        mockMvc.perform(get("/api/accounts/users/1"))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowRequestWithInternalToken() throws Exception {
        mockMvc.perform(get("/api/accounts/users/1").header("X-Internal-Token", "dev-internal-token"))
                .andExpect(status().isOk());
    }
}
