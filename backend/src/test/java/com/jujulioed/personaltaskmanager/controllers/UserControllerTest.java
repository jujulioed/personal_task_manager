package com.jujulioed.personaltaskmanager.controllers;

import com.jujulioed.personaltaskmanager.dto.user.UserResponseDTO;
import com.jujulioed.personaltaskmanager.services.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldReturn200WhenUserExists() throws Exception {

        // Arrange
        UserResponseDTO user = new UserResponseDTO(
                "Julio",
                "julio@gmail.com",
                true,
                LocalDate.of(2026, 1, 1)
        );

        when(userService.findUserById(1L))
                .thenReturn(Optional.of(user));

        // Act & Assert
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Julio"))
                .andExpect(jsonPath("$.email").value("julio@gmail.com"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.registrationDate").value("2026-01-01"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userService).findUserById(1L);
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() throws Exception {

        // Arrange
        when(userService.findUserById(1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(userService).findUserById(1L);
    }
}