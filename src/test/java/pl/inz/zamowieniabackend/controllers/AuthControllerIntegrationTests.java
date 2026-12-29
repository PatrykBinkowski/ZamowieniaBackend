package pl.inz.zamowieniabackend.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.enums.Role;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.ChangePasswordRequest;
import pl.inz.zamowieniabackend.requests.LoginRequest;
import pl.inz.zamowieniabackend.requests.SignupRequest;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void login_ShouldReturnJwtToken_WhenCredentialsValid() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("admin123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(is(emptyOrNullString()))))
                .andExpect(jsonPath("$.temporaryPassword", is(false)))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = json.get("token").asText();

        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void login_ShouldReturnUnauthorized_WhenCredentialsInvalid() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid credentials"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void register_ShouldCreateUser_WhenAdminAndUsernameAvailable() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setUsername("new_auth_user");
        request.setPassword("secret123");
        request.setRole(Role.ROLE_TRADER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("User registered successfully!")));

        User saved = userRepository.findByUsername("new_auth_user").orElseThrow();
        assertEquals(Role.ROLE_TRADER, saved.getRole());
        assertTrue(passwordEncoder.matches("secret123", saved.getPassword()));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void register_ShouldReturnBadRequest_WhenUsernameAlreadyTaken() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setUsername("admin");
        request.setPassword("secret123");
        request.setRole(Role.ROLE_TRADER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Error: Username is already taken!")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void resetPassword_ShouldUpdatePasswordAndMarkTemporary_WhenAdmin() throws Exception {
        User user = new User();
        user.setUsername("reset_target");
        user.setPassword(passwordEncoder.encode("oldPass"));
        user.setRole(Role.ROLE_TRADER);
        user.setTemporaryPassword(false);
        user = userRepository.save(user);

        mockMvc.perform(post("/api/auth/resetpassword/" + user.getId())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("newTempPass"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Password reset successfully!")));

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertTrue(updated.isTemporaryPassword());
        assertTrue(passwordEncoder.matches("newTempPass", updated.getPassword()));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void resetPassword_ShouldReturnBadRequest_WhenUserNotFound() throws Exception {
        mockMvc.perform(post("/api/auth/resetpassword/999999")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("newTempPass"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("User not found")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void resetPassword_ShouldReturnBadRequest_WhenPasswordIsBlank() throws Exception {
        mockMvc.perform(post("/api/auth/resetpassword/1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Password is empty")));
    }

    @Test
    void changePassword_ShouldSucceed_WhenOldPasswordMatchesAndConfirmationMatches() throws Exception {
        User user = new User();
        user.setUsername("change_pw_user");
        user.setPassword(passwordEncoder.encode("oldPass123"));
        user.setRole(Role.ROLE_WAREHOUSEMAN);
        user.setTemporaryPassword(true);
        user = userRepository.save(user);

        ChangePasswordRequest request = new ChangePasswordRequest(
                "change_pw_user", "oldPass123", "newPass456", "newPass456");

        mockMvc.perform(post("/api/auth/changepassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Password changed successfully!")));

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertFalse(updated.isTemporaryPassword());
        assertTrue(passwordEncoder.matches("newPass456", updated.getPassword()));
    }

    @Test
    void changePassword_ShouldReturnBadRequest_WhenOldPasswordIncorrect() throws Exception {
        User user = new User();
        user.setUsername("change_pw_bad_old");
        user.setPassword(passwordEncoder.encode("correctOld"));
        user.setRole(Role.ROLE_TRADER);
        userRepository.save(user);

        ChangePasswordRequest request = new ChangePasswordRequest(
                "change_pw_bad_old", "wrongOld", "newPass", "newPass");

        mockMvc.perform(post("/api/auth/changepassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Old password is incorrect")));
    }

    @Test
    void changePassword_ShouldReturnBadRequest_WhenConfirmationDoesNotMatch() throws Exception {
        User user = new User();
        user.setUsername("change_pw_mismatch");
        user.setPassword(passwordEncoder.encode("correctOld"));
        user.setRole(Role.ROLE_TRADER);
        userRepository.save(user);

        ChangePasswordRequest request = new ChangePasswordRequest(
                "change_pw_mismatch", "correctOld", "newPass1", "newPass2");

        mockMvc.perform(post("/api/auth/changepassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("New password and confirmation do not match")));
    }

    @Test
    void changePassword_ShouldReturnBadRequest_WhenUserNotFound() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest(
                "non_existent_user", "old", "new", "new");

        mockMvc.perform(post("/api/auth/changepassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("User not found")));
    }
}
