package edu.cit.salleh.ecoquest.quest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class QuestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    @BeforeEach
    void setUp() throws Exception {
        // Use timestamp to ensure unique email every test run
        String uniqueEmail = "questtester" + System.currentTimeMillis() + "@ecoquest.com";

        String registerBody = String.format("""
            {
                "name": "Quest Tester",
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

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        authToken = json.get("token").asText();
    }

    // TC-11: Get all quests with valid token
    @Test
    void testGetAllQuests_WithValidToken_Returns200() throws Exception {
        mockMvc.perform(get("/api/quests")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk());
    }

    // TC-12: Get all quests without token
    @Test
    void testGetAllQuests_WithoutToken_Returns403() throws Exception {
        mockMvc.perform(get("/api/quests"))
                .andExpect(status().isForbidden());
    }

    // TC-13: Complete a quest
    @Test
    void testCompleteQuest_ValidQuest_Returns200() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/quests")
                        .header("Authorization", "Bearer " + authToken))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode quests = objectMapper.readTree(response);
        long questId = quests.get(0).get("id").asLong();

        mockMvc.perform(post("/api/quests/" + questId + "/complete")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk());
    }

    // TC-14: Complete same quest twice returns 409
    @Test
    void testCompleteQuest_AlreadyCompleted_Returns409() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/quests")
                        .header("Authorization", "Bearer " + authToken))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode quests = objectMapper.readTree(response);
        long questId = quests.get(0).get("id").asLong();

        // Complete once
        mockMvc.perform(post("/api/quests/" + questId + "/complete")
                .header("Authorization", "Bearer " + authToken));

        // Complete again - expect 409
        mockMvc.perform(post("/api/quests/" + questId + "/complete")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isConflict());
    }
}