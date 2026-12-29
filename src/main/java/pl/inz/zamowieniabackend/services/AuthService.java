package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.config.JwtUtils;
import pl.inz.zamowieniabackend.entities.User;
import pl.inz.zamowieniabackend.repositories.UserRepository;
import pl.inz.zamowieniabackend.requests.ChangePasswordRequest;
import pl.inz.zamowieniabackend.requests.SignupRequest;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    public Map<String, Object> authenticate(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return Map.of(
                "token", jwt,
                "temporaryPassword", user.isTemporaryPassword()
        );
    }

    public User register(SignupRequest signupRequest) {
        return userService.createUser(signupRequest);
    }

    public void resetPassword(Long id, String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is empty");
        }
        userService.resetPassword(id, password);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest changePasswordRequest) {
        User user = userRepository.findByUsername(changePasswordRequest.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        if (changePasswordRequest.getNewPassword() == null
                || !changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }
        if (changePasswordRequest.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("Password is empty");
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        user.setTemporaryPassword(false);
        userRepository.save(user);
    }
}
