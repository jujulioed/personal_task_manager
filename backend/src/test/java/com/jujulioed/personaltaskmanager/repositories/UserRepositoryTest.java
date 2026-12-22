package com.jujulioed.personaltaskmanager.repositories;

import com.jujulioed.personaltaskmanager.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Teste de integração de repository utilizando h2
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private User createUser() {
        return new User(
                null,
                "Julio",
                "julio@example.com",
                "example-password-hash",
                true,
                LocalDate.of(2026, 1, 1)
        );
    }

    @Test
    void shouldSaveAndRetrieveUser() {

        // Arrange
        User user = createUser();

        // Act
        User savedUser = userRepository.saveAndFlush(user);
        entityManager.clear();

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        // Assert
        assertNotNull(savedUser.getId());
        assertTrue(result.isPresent());

        User foundUser = result.get();

        assertEquals(savedUser.getId(), foundUser.getId());
        assertEquals(user.getName(), foundUser.getName());
        assertEquals(user.getEmail(), foundUser.getEmail());
        assertEquals(user.getPasswordHash(), foundUser.getPasswordHash());
        assertEquals(user.isActive(), foundUser.isActive());
        assertEquals(user.getRegistrationDate(), foundUser.getRegistrationDate());
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {

        // Act
        Optional<User> result =
                userRepository.findById(Long.MAX_VALUE);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectDuplicateEmail() {

        // Arrange
        User firstUser = createUser();
        userRepository.saveAndFlush(firstUser);

        User secondUser = createUser();

        // Act & Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(secondUser)
        );
    }

    @Test
    void shouldRejectNullName() {

        // Arrange
        User user = createUser();
        user.setName(null);

        // Act & Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user)
        );
    }

    @Test
    void shouldRejectNullEmail() {

        // Arrange
        User user = createUser();
        user.setEmail(null);

        // Act & Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user)
        );
    }

    @Test
    void shouldRejectNullPasswordHash() {

        // Arrange
        User user = createUser();
        user.setPasswordHash(null);

        // Act & Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user)
        );
    }

    @Test
    void shouldRejectNullRegistrationDate() {

        // Arrange
        User user = createUser();
        user.setRegistrationDate(null);

        // Act & Assert
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user)
        );
    }
}