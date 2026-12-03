package ru.akartashov58.userwallet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.akartashov58.userwallet.entity.UserEmail;
import ru.akartashov58.userwallet.repository.UserEmailRepository;
import ru.akartashov58.userwallet.service.auth.JwtService;
import ru.akartashov58.userwallet.service.email.dto.CreateEmailRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.akartashov58.userwallet.Constants.API_VERSION;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
@Import(UserEmailControllerTest.TestSecurityConfig.class)
@Sql(scripts = "/sql/user-email-test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class UserEmailControllerTest {

    public static final long USER_ID = 1L;
    public static final String EXIST_EMAIL = "test@example.com";
    public static final String NEW_EMAIL = "test2@example.com";

    String AUTHORIZATION = "Authorization";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @TestConfiguration
    static class TestSecurityConfig {
        @Bean
        public ObjectMapper createObjectMapper() {
            return new ObjectMapper();
        }
    }

    @Autowired
    MockMvc mockMvc;
    @Autowired
    JwtService jwtService;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    UserEmailRepository userEmailRepository;


    @Test
    @SneakyThrows
    void create_successTest() {
        String token = generateToken(USER_ID);

        mockMvc.perform(post(API_VERSION + "/users/current/emails")
                        .header(AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateEmailRequest(NEW_EMAIL)))
                )
                .andExpect(status().isCreated());

        List<UserEmail> emails = userEmailRepository.findAllByUserId(USER_ID);
        assertEquals(2, emails.size());
        assertEquals(EXIST_EMAIL, emails.get(0).getEmail());
        assertEquals(NEW_EMAIL, emails.get(1).getEmail());
    }

    @Test
    @SneakyThrows
    void create_unauthorizedTest() {
        mockMvc.perform(post(API_VERSION + "/users/current/emails")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateEmailRequest(NEW_EMAIL)))
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    @SneakyThrows
    void create_existEmailTest() {
        String token = generateToken(USER_ID);
        mockMvc.perform(post(API_VERSION + "/users/current/emails")
                        .header(AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateEmailRequest(EXIST_EMAIL)))
                )
                .andExpect(status().isConflict());
    }

    @Test
    @SneakyThrows
    void create_notValidEmailTest() {
        String token = generateToken(USER_ID);
        mockMvc.perform(post(API_VERSION + "/users/current/emails")
                        .header(AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateEmailRequest("test")))
                )
                .andExpect(status().isBadRequest());
    }

    private String generateToken(Long userId) {
        return jwtService.generateToken(userId);
    }

}
