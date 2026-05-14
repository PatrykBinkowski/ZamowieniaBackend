package pl.inz.zamowieniabackend.controllers;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.config.JwtUtils;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.ChangePasswordRequest;
import pl.inz.zamowieniabackend.requests.SignupRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.get("username"), loginRequest.get("password")));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        User user = userRepository.findByUsername(loginRequest.get("username")).orElseThrow();
        HashMap<String, Object> map = new HashMap<>();
        map.put("token", jwt);
        map.put("temporaryPassword", user.isTemporaryPassword());

        return ResponseEntity.ok(map);
    }

    @PostMapping("/register")
    //@RolesAllowed("ADMIN")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signupRequest) {
        if (userRepository.findByUsername(signupRequest.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error: Username is already taken!"));
        }

        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setRole(signupRequest.getRole() != null ? signupRequest.getRole() : User.Role.ROLE_TRADER);
        user.setTemporaryPassword(false);

        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "User registered successfully!"));
    }

    @PostMapping("/resetpassword/{id}")
    //@RolesAllowed("ADMIN")
    public ResponseEntity<?> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> resetPasswordRequest) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));

        if(!resetPasswordRequest.containsKey("newPassword") || !resetPasswordRequest.containsKey("confirmPassword")) throw new IllegalArgumentException("Missing required fields");
        if(passwordEncoder.matches(resetPasswordRequest.get("newPassword"), user.getPassword())) throw new IllegalArgumentException("New password cannot be the same as the old password");

        user.setTemporaryPassword(true);
        user.setPassword(passwordEncoder.encode(resetPasswordRequest.get("newPassword")));
        return ResponseEntity.ok(Map.of("message", "Password reset successfully!"));
    }

    @PostMapping("/changepassword")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest) {
        User user = userRepository.findByUsername(changePasswordRequest.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));

        if(passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword())) throw new IllegalArgumentException("Old password is incorrect");
        if(!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) throw new IllegalArgumentException("New password and confirmation do not match");

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        return ResponseEntity.ok(Map.of("message", "Password changed successfully!"));
    }
}
