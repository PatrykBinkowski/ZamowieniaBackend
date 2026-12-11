package pl.inz.zamowieniabackend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.enums.Role;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.SignupRequest;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
class UserControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void getAllUsers_ShouldReturnUserList() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[*].username", hasItem("admin")));
    }

    @Test
    @WithMockUser(username = "trader", roles = {"TRADER"})
    void getAllUsers_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getUserById_ShouldReturnUser_WhenExists() throws Exception {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        mockMvc.perform(get("/api/users/" + admin.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("admin")))
                .andExpect(jsonPath("$.role", is("ROLE_ADMIN")));
    }

    @Test
    void getUserById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/users/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createUser_ShouldCreateAndReturnUser() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setUsername("created_user");
        request.setPassword("pass123");
        request.setRole(Role.ROLE_ACCOUNTANT);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.username", is("created_user")))
                .andExpect(jsonPath("$.role", is("ROLE_ACCOUNTANT")));
    }

    @Test
    void createUser_ShouldReturnBadRequest_WhenUsernameExists() throws Exception {
        SignupRequest request = new SignupRequest();
        request.setUsername("admin");
        request.setPassword("pass123");
        request.setRole(Role.ROLE_TRADER);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Error: Username is already taken!")));
    }

    @Test
    void updateUser_ShouldUpdateAndReturnUser_WhenExists() throws Exception {
        User user = new User();
        user.setUsername("user_to_update");
        user.setPassword(passwordEncoder.encode("oldpass"));
        user.setRole(Role.ROLE_TRADER);
        user.setTemporaryPassword(false);
        user = userRepository.save(user);

        User updatePayload = new User();
        updatePayload.setUsername("user_updated");
        updatePayload.setPassword("newpass");
        updatePayload.setRole(Role.ROLE_WAREHOUSEMAN);
        updatePayload.setTemporaryPassword(true);

        mockMvc.perform(put("/api/users/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("user_updated")))
                .andExpect(jsonPath("$.role", is("ROLE_WAREHOUSEMAN")))
                .andExpect(jsonPath("$.temporaryPassword", is(true)));

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("newpass", updated.getPassword()));
    }

    @Test
    void updateUser_ShouldReturnBadRequest_WhenUserNotFound() throws Exception {
        User updatePayload = new User();
        updatePayload.setUsername("missing");
        updatePayload.setRole(Role.ROLE_TRADER);

        mockMvc.perform(put("/api/users/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("User not found")));
    }

    @Test
    void deleteUser_ShouldDeleteUser() throws Exception {
        User user = new User();
        user.setUsername("user_to_delete");
        user.setPassword(passwordEncoder.encode("pass"));
        user.setRole(Role.ROLE_TRADER);
        user = userRepository.save(user);

        mockMvc.perform(delete("/api/users/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("User deleted successfully!")));

        assertTrue(userRepository.findById(user.getId()).isEmpty());
    }

    @Test
    void deleteUser_ShouldReturnBadRequest_WhenDeletingSelf() throws Exception {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        mockMvc.perform(delete("/api/users/" + admin.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Cannot delete the currently logged-in user.")));

        assertTrue(userRepository.findById(admin.getId()).isPresent());
    }
}
