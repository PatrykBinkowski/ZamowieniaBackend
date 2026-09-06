package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.config.JwtUtils;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.enums.Role;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.ChangePasswordRequest;
import pl.inz.zamowieniabackend.requests.LoginRequest;
import pl.inz.zamowieniabackend.requests.SignupRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.inz.zamowieniabackend.services.UserService;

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
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        System.out.println(loginRequest);
        HashMap<String, Object> map = new HashMap<>();
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            System.out.println(authentication);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            User user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow();

            map.put("token", jwt);
            map.put("temporaryPassword", user.isTemporaryPassword());
        } catch (BadCredentialsException e) {
            System.out.println(e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        return ResponseEntity.ok(map);
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signupRequest) {
        try {
            userService.createUser(signupRequest);
            return ResponseEntity.ok(Map.of("message", "User registered successfully!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/resetpassword/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> resetPassword(@PathVariable Long id, @RequestBody String password) {
        try {
            if(password.isEmpty()) {
                return ResponseEntity.badRequest().body("Password is empty");
            }
            userService.resetPassword(id, password);
            return ResponseEntity.ok(Map.of("message", "Password reset successfully!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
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
