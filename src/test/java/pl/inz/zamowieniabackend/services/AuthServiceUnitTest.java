package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.inz.zamowieniabackend.config.JwtUtils;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.enums.Role;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.ChangePasswordRequest;
import pl.inz.zamowieniabackend.requests.SignupRequest;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthService authService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticate_ShouldReturnTokenAndTemporaryFlagAndSetSecurityContext() {
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", "admin123");
        User user = new User();
        user.setUsername("admin");
        user.setTemporaryPassword(true);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        Map<String, Object> result = authService.authenticate("admin", "admin123");

        assertEquals("jwt-token", result.get("token"));
        assertEquals(true, result.get("temporaryPassword"));
        assertSame(authentication, SecurityContextHolder.getContext().getAuthentication());
        verify(jwtUtils).generateJwtToken(authentication);
        verify(userRepository).findByUsername("admin");
    }

    @Test
    void authenticate_ShouldPropagateBadCredentialsWithoutGeneratingJwtOrQueryingUser() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.authenticate("admin", "wrong"));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtUtils, never()).generateJwtToken(any());
        verify(userRepository, never()).findByUsername(anyString());
    }

    @Test
    void register_ShouldDelegateToUserServiceCreateUser() {
        SignupRequest request = new SignupRequest();
        request.setUsername("newuser");
        request.setPassword("secret");
        request.setRole(Role.ROLE_TRADER);

        User created = new User();
        created.setUsername("newuser");
        created.setRole(Role.ROLE_TRADER);
        when(userService.createUser(request)).thenReturn(created);

        User result = authService.register(request);

        assertSame(created, result);
        verify(userService).createUser(request);
    }

    @Test
    void resetPassword_ShouldDelegateToUserService_WhenPasswordValid() {
        authService.resetPassword(5L, "newTempPass");

        verify(userService).resetPassword(5L, "newTempPass");
    }

    @Test
    void resetPassword_ShouldThrowException_WhenPasswordBlankOrNull() {
        IllegalArgumentException blankEx = assertThrows(
                IllegalArgumentException.class, () -> authService.resetPassword(5L, "   "));
        assertEquals("Password is empty", blankEx.getMessage());

        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class, () -> authService.resetPassword(5L, null));
        assertEquals("Password is empty", nullEx.getMessage());

        verify(userService, never()).resetPassword(anyLong(), any());
    }

    @Test
    void changePassword_ShouldEncodePasswordAndClearTemporaryFlag_WhenValid() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encodedOld");
        user.setTemporaryPassword(true);

        ChangePasswordRequest request = new ChangePasswordRequest("alice", "oldPass", "newPass", "newPass");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOld")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNew");

        authService.changePassword(request);

        assertEquals("encodedNew", user.getPassword());
        assertFalse(user.isTemporaryPassword());
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_ShouldThrowException_WhenUserNotFound() {
        ChangePasswordRequest request = new ChangePasswordRequest("missing", "old", "new", "new");
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> authService.changePassword(request));
        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowException_WhenOldPasswordIncorrect() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encodedOld");

        ChangePasswordRequest request = new ChangePasswordRequest("alice", "wrongOld", "newPass", "newPass");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOld", "encodedOld")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> authService.changePassword(request));
        assertEquals("Old password is incorrect", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowException_WhenConfirmationDoesNotMatch() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encodedOld");

        ChangePasswordRequest request = new ChangePasswordRequest("alice", "oldPass", "newPass1", "newPass2");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOld")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> authService.changePassword(request));
        assertEquals("New password and confirmation do not match", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_ShouldThrowException_WhenNewPasswordIsBlank() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encodedOld");

        ChangePasswordRequest request = new ChangePasswordRequest("alice", "oldPass", "   ", "   ");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOld")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> authService.changePassword(request));
        assertEquals("Password is empty", ex.getMessage());
        verify(userRepository, never()).save(any());
    }
}
