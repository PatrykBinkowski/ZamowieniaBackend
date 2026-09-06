package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.enums.Role;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.SignupRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_ShouldSaveUser_WhenUsernameIsAvailable() {
        SignupRequest request = new SignupRequest();
        request.setUsername("newuser");
        request.setPassword("pass");
        request.setRole(Role.ROLE_ADMIN);

        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(request);

        assertNotNull(result);
        assertEquals("newuser", result.getUsername());
        assertEquals("encodedPass", result.getPassword());
        assertEquals(Role.ROLE_ADMIN, result.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenUsernameExists() {
        SignupRequest request = new SignupRequest();
        request.setUsername("existing");

        when(userRepository.findByUsername("existing")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void resetPassword_ShouldUpdatePasswordAndSetTemporary() {
        User user = new User();
        user.setId(1L);
        user.setPassword("old");
        user.setTemporaryPassword(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new")).thenReturn("encodedNew");

        userService.resetPassword(1L, "new");

        assertEquals("encodedNew", user.getPassword());
        assertTrue(user.isTemporaryPassword());
        verify(userRepository).save(user);
    }
}
