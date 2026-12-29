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

import java.util.List;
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
    void findAll_ShouldReturnAllUsers() {
        User u1 = new User();
        u1.setUsername("u1");
        User u2 = new User();
        u2.setUsername("u2");
        when(userRepository.findAll()).thenReturn(List.of(u1, u2));

        List<User> result = userService.findAll();

        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void findById_ShouldReturnUser_WhenExists() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Optional<User> result = userService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findByUsername_ShouldReturnUser_WhenExists() {
        User user = new User();
        user.setUsername("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByUsername("admin");

        assertTrue(result.isPresent());
        assertEquals("admin", result.get().getUsername());
    }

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
        assertFalse(result.isTemporaryPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_ShouldDefaultToTraderRole_WhenRoleIsNull() {
        SignupRequest request = new SignupRequest();
        request.setUsername("trader");
        request.setPassword("pass");
        request.setRole(null);

        when(userRepository.findByUsername("trader")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(request);

        assertEquals(Role.ROLE_TRADER, result.getRole());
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
    void updateUser_ShouldUpdateFieldsAndEncodePassword_WhenPasswordProvided() {
        User existing = new User();
        existing.setId(1L);
        existing.setUsername("oldName");
        existing.setPassword("oldEncoded");
        existing.setRole(Role.ROLE_TRADER);
        existing.setTemporaryPassword(false);

        User details = new User();
        details.setUsername("newName");
        details.setPassword("newPass");
        details.setRole(Role.ROLE_ACCOUNTANT);
        details.setTemporaryPassword(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newPass")).thenReturn("newEncoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, details);

        assertEquals("newName", result.getUsername());
        assertEquals("newEncoded", result.getPassword());
        assertEquals(Role.ROLE_ACCOUNTANT, result.getRole());
        assertTrue(result.isTemporaryPassword());
        verify(userRepository).save(existing);
    }

    @Test
    void updateUser_ShouldKeepExistingPassword_WhenPasswordBlankOrNull() {
        User existing = new User();
        existing.setId(1L);
        existing.setUsername("oldName");
        existing.setPassword("oldEncoded");
        existing.setRole(Role.ROLE_TRADER);

        User details = new User();
        details.setUsername("newName");
        details.setPassword("");
        details.setRole(Role.ROLE_WAREHOUSEMAN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, details);

        assertEquals("oldEncoded", result.getPassword());
        assertEquals(Role.ROLE_WAREHOUSEMAN, result.getRole());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(99L, new User()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_ShouldDeleteById() {
        userService.deleteUser(5L);

        verify(userRepository).deleteById(5L);
    }

    @Test
    void deleteUserWithCurrentUsername_ShouldDelete_WhenDifferentUser() {
        User target = new User();
        target.setId(5L);
        target.setUsername("other");
        when(userRepository.findById(5L)).thenReturn(Optional.of(target));

        userService.deleteUser(5L, "admin");

        verify(userRepository).deleteById(5L);
    }

    @Test
    void deleteUserWithCurrentUsername_ShouldThrowException_WhenDeletingSelf() {
        User target = new User();
        target.setId(1L);
        target.setUsername("admin");
        when(userRepository.findById(1L)).thenReturn(Optional.of(target));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> userService.deleteUser(1L, "admin"));

        assertEquals("Cannot delete the currently logged-in user.", ex.getMessage());
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteUserWithCurrentUsername_ShouldDeleteById_WhenTargetNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        userService.deleteUser(99L, "admin");

        verify(userRepository).deleteById(99L);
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

    @Test
    void resetPassword_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.resetPassword(99L, "new"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void resetPassword_ShouldThrowException_WhenPasswordIsBlank() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> userService.resetPassword(1L, "   "));

        assertEquals("Password is empty", ex.getMessage());
        verify(userRepository, never()).findById(anyLong());
        verify(userRepository, never()).save(any(User.class));
    }
}
