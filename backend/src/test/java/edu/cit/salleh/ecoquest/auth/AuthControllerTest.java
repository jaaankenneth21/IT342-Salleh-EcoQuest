package edu.cit.salleh.ecoquest.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // TC-01: Valid registration
    @Test
    void testRegister_ValidData_Returns200() throws Exception {
        String uniqueEmail = "testregister" + System.currentTimeMillis() + "@ecoquest.com";
        String body = String.format("""
            {
                "name": "Test User",
                "email": "%s",
                "password": "Test1234!"
            }
            """, uniqueEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    // TC-02: Invalid login
    @Test
    void testLogin_InvalidCredentials_Returns401() throws Exception {
        String body = """
            {
                "email": "wrong@ecoquest.com",
                "password": "wrongpassword"
            }
            """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    // TC-03: Valid login
    @Test
    void testLogin_ValidCredentials_Returns200() throws Exception {
        String uniqueEmail = "logintest" + System.currentTimeMillis() + "@ecoquest.com";

        String registerBody = String.format("""
            {
                "name": "Login Tester",
                "email": "%s",
                "password": "Test1234!"
            }
            """, uniqueEmail);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody));

        String loginBody = String.format("""
            {
                "email": "%s",
                "password": "Test1234!"
            }
            """, uniqueEmail);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk());
    }
}