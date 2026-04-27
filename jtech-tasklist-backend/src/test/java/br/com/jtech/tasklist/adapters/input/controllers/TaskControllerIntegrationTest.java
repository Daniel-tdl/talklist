package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.LoginRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RegisterRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TaskRequest;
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
 * Integration tests for Task CRUD controllers.
 * Validates: Requirements 15.2, 15.4
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TASKS_URL = "/api/v1/tasks";
    private static final String LISTS_URL = "/api/v1/lists";
    private static final String AUTH_URL = "/api/v1/auth";

    private static String userAToken;
    private static String userBToken;
    private static String userAListId;
    private static String createdTaskId;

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

    // ---- Setup: register two users and create a tasklist for User A ----

    @Test
    @Order(1)
    @DisplayName("Setup: register and login two users, create tasklist for User A")
    void setup_registerUsersAndCreateList() throws Exception {
        userAToken = registerAndLogin("Task User A", "taskusera@test.com", "password123");
        userBToken = registerAndLogin("Task User B", "taskuserb@test.com", "password123");
        Assertions.assertNotNull(userAToken);
        Assertions.assertNotNull(userBToken);

        // Create a tasklist for User A
        TasklistRequest listRequest = TasklistRequest.builder().name("User A Tasks").build();
        MvcResult listResult = mockMvc.perform(post(LISTS_URL)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(listRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        userAListId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .get("id").asText();
        Assertions.assertNotNull(userAListId);
    }

    // ---- POST /api/v1/tasks ----

    @Test
    @Order(2)
    @DisplayName("POST /tasks with valid data should return 201 with task data")
    void create_withValidData_shouldReturn201() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Implement login")
                .description("Create login screen")
                .tasklistId(userAListId)
                .build();

        MvcResult result = mockMvc.perform(post(TASKS_URL)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Implement login"))
                .andExpect(jsonPath("$.description").value("Create login screen"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.tasklistId").value(userAListId))
                .andReturn();

        createdTaskId = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText();
    }

    @Test
    @Order(3)
    @DisplayName("POST /tasks with empty title should return 400")
    void create_withEmptyTitle_shouldReturn400() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("")
                .tasklistId(userAListId)
                .build();

        mockMvc.perform(post(TASKS_URL)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    @DisplayName("POST /tasks in another user's list should return 403")
    void create_inAnotherUsersList_shouldReturn403() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Hacked task")
                .tasklistId(userAListId)
                .build();

        mockMvc.perform(post(TASKS_URL)
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ---- GET /api/v1/tasks?listId={uuid} ----

    @Test
    @Order(5)
    @DisplayName("GET /tasks?listId should return 200 with only user's tasks")
    void findByListId_shouldReturnOnlyUserTasks() throws Exception {
        mockMvc.perform(get(TASKS_URL)
                        .param("listId", userAListId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Implement login"));
    }

    // ---- GET /api/v1/tasks/{id} ----

    @Test
    @Order(6)
    @DisplayName("GET /tasks/{id} should return 200 with task data")
    void findById_shouldReturn200() throws Exception {
        mockMvc.perform(get(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdTaskId))
                .andExpect(jsonPath("$.title").value("Implement login"));
    }

    @Test
    @Order(7)
    @DisplayName("GET /tasks/{id} with non-existent id should return 404")
    void findById_withNonExistentId_shouldReturn404() throws Exception {
        String fakeId = "00000000-0000-0000-0000-000000000000";

        mockMvc.perform(get(TASKS_URL + "/" + fakeId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    @DisplayName("GET /tasks/{id} by another user should return 403")
    void findById_byAnotherUser_shouldReturn403() throws Exception {
        mockMvc.perform(get(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isForbidden());
    }

    // ---- PUT /api/v1/tasks/{id} ----

    @Test
    @Order(9)
    @DisplayName("PUT /tasks/{id} with valid data should return 200 with updated task")
    void update_withValidData_shouldReturn200() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Implement login v2")
                .description("Updated description")
                .completed(true)
                .tasklistId(userAListId)
                .build();

        mockMvc.perform(put(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdTaskId))
                .andExpect(jsonPath("$.title").value("Implement login v2"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @Order(10)
    @DisplayName("PUT /tasks/{id} with non-existent id should return 404")
    void update_withNonExistentId_shouldReturn404() throws Exception {
        String fakeId = "00000000-0000-0000-0000-000000000000";
        TaskRequest request = TaskRequest.builder()
                .title("Ghost task")
                .tasklistId(userAListId)
                .build();

        mockMvc.perform(put(TASKS_URL + "/" + fakeId)
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(11)
    @DisplayName("PUT /tasks/{id} by another user should return 403")
    void update_byAnotherUser_shouldReturn403() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Hacked update")
                .tasklistId(userAListId)
                .build();

        mockMvc.perform(put(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ---- DELETE /api/v1/tasks/{id} ----

    @Test
    @Order(12)
    @DisplayName("DELETE /tasks/{id} by another user should return 403")
    void delete_byAnotherUser_shouldReturn403() throws Exception {
        mockMvc.perform(delete(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(13)
    @DisplayName("DELETE /tasks/{id} with non-existent id should return 404")
    void delete_withNonExistentId_shouldReturn404() throws Exception {
        String fakeId = "00000000-0000-0000-0000-000000000000";

        mockMvc.perform(delete(TASKS_URL + "/" + fakeId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(14)
    @DisplayName("DELETE /tasks/{id} by owner should return 204")
    void delete_byOwner_shouldReturn204() throws Exception {
        mockMvc.perform(delete(TASKS_URL + "/" + createdTaskId)
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isNoContent());
    }
}
