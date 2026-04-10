package com.disaster.service;
import com.disaster.dto.AuthDtos;
import com.disaster.entity.User;   
import com.disaster.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }
    public AuthDtos.AuthResponse login(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return new AuthDtos.AuthResponse(false, "Username and password are required.");
        }
        Optional<User> opt = userRepository.findByUsername(username.trim());
        if (opt.isEmpty()) {
            return new AuthDtos.AuthResponse(false, "Invalid username or password.");
        }
        User u = opt.get();
        if (!passwordEncoder.matches(password, u.getPassword())) {
            return new AuthDtos.AuthResponse(false, "Invalid username or password.");
        }

        return AuthDtos.AuthResponse.ok(u.getId(), u.getUsername());
    }
    public AuthDtos.AuthResponse register(String username, String password, String confirmPassword) {
        if (username == null || username.isBlank()) {
            return new AuthDtos.AuthResponse(false, "Username is required.");
        }
        if (password == null || password.length() < 4) {
            return new AuthDtos.AuthResponse(false, "Password must be at least 4 characters.");
        }
        if (!password.equals(confirmPassword)) {
            return new AuthDtos.AuthResponse(false, "Passwords do not match.");
        }
        if (userRepository.existsByUsername(username.trim())) {
            return new AuthDtos.AuthResponse(false, "Username already exists.");
        }
        String hash = passwordEncoder.encode(password);
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(hash);
        userRepository.save(user);
        return new AuthDtos.AuthResponse(true, "Registration successful. Please login.");
    }
}
