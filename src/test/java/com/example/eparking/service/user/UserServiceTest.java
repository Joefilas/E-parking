package com.example.eparking.service.user;

import com.example.eparking.domain.enums.Role;
import com.example.eparking.domain.user.User;
import com.example.eparking.repository.user.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("user@example.com");
        user.setFullName("Test User");
        user.setRole(Role.DRIVER);
    }

    @Test
    void getCurrentUserInfo_shouldReturnUserData() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        Map<String, Object> result = userService.getCurrentUserInfo("user@example.com");

        assertEquals("user@example.com", result.get("email"));
        assertEquals("Test User", result.get("fullName"));
        assertEquals("DRIVER", result.get("role"));
    }

    @Test
    void updateProfile_shouldUpdatePhoneAndRoleAndAuth() {
        String adminEmail = user.getEmail(); // Simulate admin env match
        user.setPhoneNumber(null);
        user.setRole(Role.DRIVER); // start as driver

        // Mock ENV manually
        userService = new UserService(userRepository) {
            @Override
            public void updateProfile(String email, String phone, String role) {
                this.adminEmail = adminEmail; // override with test email
                super.updateProfile(email, phone, role);
            }
        };

        // Set initial authentication in context
        Authentication currentAuth = new UsernamePasswordAuthenticationToken("principal", "credentials");
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(currentAuth);
        SecurityContextHolder.setContext(context);

        when(userRepository.findByEmail(adminEmail)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        userService.updateProfile(adminEmail, "07777777777", "admin");

        assertEquals("07777777777", user.getPhoneNumber());
        assertEquals(Role.ADMIN, user.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void updateProfile_shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                userService.updateProfile("missing@example.com", "1234", "driver"));
    }
}
