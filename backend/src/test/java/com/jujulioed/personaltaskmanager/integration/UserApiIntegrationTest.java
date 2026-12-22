package com.jujulioed.personaltaskmanager.integration;

import com.jujulioed.personaltaskmanager.entity.User;
import com.jujulioed.personaltaskmanager.repositories.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldReturn200WhenUserExists() throws Exception {

        // Arrange
        User user = new User(
                null,
                "Julio",
                "julio@example.com",
                "example-password-hash",
                true,
                LocalDate.of(2026, 1, 1)
        );

        User savedUser = userRepository.saveAndFlush(user);
        entityManager.clear();

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.name").value("Julio"))
                .andExpect(jsonPath("$.email").value("julio@example.com"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.registrationDate").value("2026-01-01"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() throws Exception {

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}