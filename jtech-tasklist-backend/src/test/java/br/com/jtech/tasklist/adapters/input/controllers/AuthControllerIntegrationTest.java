package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.LoginRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RefreshRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RegisterRequest;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for authentication controllers: Register, Login, Refresh.
 * Validates: Requirements 15.2, 15.5
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String refreshToken;

    private static final String BASE_URL = "/api/v1/auth";
    private static final String REGISTER_URL = BASE_URL + "/register";
    private static final String LOGIN_URL = BASE_URL + "/login";
    private static final String REFRESH_URL = BASE_URL + "/refresh";

    private static final String TEST_NAME = "Test User";
    private static final String TEST_EMAIL = "testuser@example.com";
    private static final String TEST_PASSWORD = "password123";

    @Test
    @Order(1)
    @DisplayName("POST /register with valid data should return 201 with user data")
    void register_withValidData_shouldReturn201() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .build();

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value(TEST_NAME))
                .andExpect(jsonPath("$.email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @Order(2)
    @DisplayName("POST /register with duplicate email should return 409")
    void register_withDuplicateEmail_shouldReturn409() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .build();

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @Order(3)
    @DisplayName("POST /register with missing fields should return 400")
    void register_withMissingFields_shouldReturn400() throws Exception {
        RegisterRequest request = RegisterRequest.builder().build();

        mockMvc.perform(post(REGISTER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    @DisplayName("POST /login with valid credentials should return 200 with tokens and user")
    void login_withValidCredentials_shouldReturn200() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email(TEST_EMAIL)
                .password(TEST_PASSWORD)
                .build();

        MvcResult result = mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.user").isNotEmpty())
                .andExpect(jsonPath("$.user.id").isNotEmpty())
                .andExpect(jsonPath("$.user.name").value(TEST_NAME))
                .andExpect(jsonPath("$.user.email").value(TEST_EMAIL))
                .andReturn();

        // Store refresh token for later use in refresh test
        String responseBody = result.getResponse().getContentAsString();
        refreshToken = objectMapper.readTree(responseBody).get("refreshToken").asText();
    }

    @Test
    @Order(5)
    @DisplayName("POST /login with wrong password should return 401")
    void login_withWrongPassword_shouldReturn401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email(TEST_EMAIL)
                .password("wrongpassword")
                .build();

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(6)
    @DisplayName("POST /login with non-existent email should return 401")
    void login_withNonExistentEmail_shouldReturn401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("nonexistent@example.com")
                .password(TEST_PASSWORD)
                .build();

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(7)
    @DisplayName("POST /refresh with valid refresh token should return 200 with new tokens")
    void refresh_withValidToken_shouldReturn200() throws Exception {
        Assertions.assertNotNull(refreshToken, "Refresh token should have been set by login test");

        RefreshRequest request = RefreshRequest.builder()
                .refreshToken(refreshToken)
                .build();

        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    @Order(8)
    @DisplayName("POST /refresh with invalid token should return 401")
    void refresh_withInvalidToken_shouldReturn401() throws Exception {
        RefreshRequest request = RefreshRequest.builder()
                .refreshToken("invalid.token.value")
                .build();

        mockMvc.perform(post(REFRESH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
