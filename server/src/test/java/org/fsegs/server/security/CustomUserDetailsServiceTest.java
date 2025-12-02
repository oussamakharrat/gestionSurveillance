package org.fsegs.server.security;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.repository.EnseignantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private Enseignant enseignant;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant();
        enseignant.setEmail("test@example.com");
        enseignant.setPassword("password");
        enseignant.setRole("PROFESSOR");
    }

    @Test
    void testLoadUserByUsername_Success_WithRole() {
        // Arrange
        when(enseignantRepository.findByEmail("test@example.com")).thenReturn(Optional.of(enseignant));

        // Act
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertEquals("test@example.com", userDetails.getUsername());
        assertEquals("password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSOR")));
        verify(enseignantRepository).findByEmail("test@example.com");
    }

    @Test
    void testLoadUserByUsername_Success_AdminRole() {
        // Arrange
        enseignant.setEmail("admin@admin.university.edu");
        enseignant.setRole(null); // No role set, should use email domain
        when(enseignantRepository.findByEmail("admin@admin.university.edu")).thenReturn(Optional.of(enseignant));

        // Act
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin@admin.university.edu");

        // Assert
        assertEquals("admin@admin.university.edu", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        verify(enseignantRepository).findByEmail("admin@admin.university.edu");
    }

    @Test
    void testLoadUserByUsername_Success_ProfessorRole() {
        // Arrange
        enseignant.setRole(null); // No role set, not admin email
        when(enseignantRepository.findByEmail("test@example.com")).thenReturn(Optional.of(enseignant));

        // Act
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("test@example.com");

        // Assert
        assertEquals("test@example.com", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSOR")));
        verify(enseignantRepository).findByEmail("test@example.com");
    }

    @Test
    void testLoadUserByUsername_UserNotFound() {
        // Arrange
        when(enseignantRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("unknown@example.com");
        });
        assert exception.getMessage().contains("User not found: unknown@example.com");
        verify(enseignantRepository).findByEmail("unknown@example.com");
    }
}