package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.LoginRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RegisterRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Tasklist CRUD controllers.
 * Validates: Requirements 15.2, 15.4
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class TasklistControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String LISTS_URL = "/api/v1/lists";
    private static final String AUTH_URL = "/api/v1/auth";

    private static String userAToken;
    private static String userBToken;
    private static String createdListId;

    // ---- Helper methods ----

    private String registerAndLogin(String name, String email, String password) throws Exception {
        RegisterRequest register = RegisterRequest.builder()
                .name(name).email(email).password(password).build();
        mockMvc.perform(post(AUTH_URL + "/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)));

        LoginRequest login = LoginRequest.builder()
                .email(email).password(password).build();
        MvcResult result = mockMvc.perform(post(AUTH_URL + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }

    // ---- Setup: register two users ----

    @Test
    @Order(1)
    @DisplayName("Setup: register and login two users")
    void setup_registerAndLoginUsers() throws Exception {
        userAToken = registerAndLogin("User A", "usera@test.com", "password123");
        userBToken = registerAndLogin("User B", "userb@test.com", "password123");
        Assertions.assertNotNull(userAToken);
        Assertions.assertNotNull(userBToken);
    }

    // ---- POST /api/v1/lists ----

    @Test
    @Order(2)
    @DisplayName("POST /lists with valid name should return 201 with tasklist data")
    void create_withValidName_shouldReturn201() throws Exception {
        TasklistRequest request = TasklistRequest.builder().name("Work").build();

        MvcResult result = mockMvc.perform(post(LISTS_URL)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Work"))
                .andReturn();

        createdListId = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText();
    }

    @Test
    @Order(3)
    @DisplayName("POST /lists with empty name should return 400")
    void create_withEmptyName_shouldReturn400() throws Exception {
        TasklistRequest request = TasklistRequest.builder().name("").build();

        mockMvc.perform(post(LISTS_URL)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ---- GET /api/v1/lists ----

    @Test
    @Order(4)
    @DisplayName("GET /lists should return 200 with only authenticated user's lists")
    void findAll_shouldReturnOnlyUserLists() throws Exception {
        // Create a list for user B
        TasklistRequest requestB = TasklistRequest.builder().name("User B List").build();
        mockMvc.perform(post(LISTS_URL)
                .header("Authorization", "Bearer " + userBToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestB)));

        // User A should only see their own list
        mockMvc.perform(get(LISTS_URL)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Work"));

        // User B should only see their own list
        mockMvc.perform(get(LISTS_URL)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("User B List"));
    }

    // ---- PUT /api/v1/lists/{id} ----

    @Test
    @Order(5)
    @DisplayName("PUT /lists/{id} with valid data should return 200 with updated tasklist")
    void update_withValidData_shouldReturn200() throws Exception {
        TasklistRequest request = TasklistRequest.builder().name("Work Updated").build();

        mockMvc.perform(put(LISTS_URL + "/" + createdListId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdListId))
                .andExpect(jsonPath("$.name").value("Work Updated"));
    }

    @Test
    @Order(6)
    @DisplayName("PUT /lists/{id} with non-existent id should return 404")
    void update_withNonExistentId_shouldReturn404() throws Exception {
        TasklistRequest request = TasklistRequest.builder().name("Ghost").build();
        String fakeId = "00000000-0000-0000-0000-000000000000";

        mockMvc.perform(put(LISTS_URL + "/" + fakeId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(7)
    @DisplayName("PUT /lists/{id} by another user should return 403")
    void update_byAnotherUser_shouldReturn403() throws Exception {
        TasklistRequest request = TasklistRequest.builder().name("Hacked").build();

        mockMvc.perform(put(LISTS_URL + "/" + createdListId)
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ---- DELETE /api/v1/lists/{id} ----

    @Test
    @Order(8)
    @DisplayName("DELETE /lists/{id} by another user should return 403")
    void delete_byAnotherUser_shouldReturn403() throws Exception {
        mockMvc.perform(delete(LISTS_URL + "/" + createdListId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(9)
    @DisplayName("DELETE /lists/{id} with non-existent id should return 404")
    void delete_withNonExistentId_shouldReturn404() throws Exception {
        String fakeId = "00000000-0000-0000-0000-000000000000";

        mockMvc.perform(delete(LISTS_URL + "/" + fakeId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(10)
    @DisplayName("DELETE /lists/{id} by owner should return 204")
    void delete_byOwner_shouldReturn204() throws Exception {
        mockMvc.perform(delete(LISTS_URL + "/" + createdListId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNoContent());
    }
}
