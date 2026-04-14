package com.example.userservice.external.services;

import com.example.userservice.external.dtos.*;
import com.example.userservice.external.entities.Token;
import com.example.userservice.external.entities.User;
import com.example.userservice.external.exceptions.custom.IDNotFoundException;
import com.example.userservice.external.repositories.TokenRepository;
import com.example.userservice.external.repositories.UserRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    /**
     * Create a new user
     */
    public UserResponseDTO createUser(UserRequestDTO request) {
        log.info("Creating new user with username: {}", request.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Build user entity
        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .gender(request.getGender())
                .age(request.getAge())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .roles(request.getRoles() != null ?
                        request.getRoles().stream().map(User.Role::valueOf).collect(Collectors.toList()) :
                        List.of(User.Role.CUSTOMER))
                .build();

        // Save user
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return mapToResponseDTO(savedUser);
    }


    /**
     * login
     */

    // Ajoutez cette méthode dans UserService.java

    public LoginResponse login(LoginRequest loginRequest) {
        log.info("Authenticating user with email: {}", loginRequest.getEmail());

        // Vérifier si l'utilisateur existe
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        // Vérifier le mot de passe
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        // Vérifier si le compte est actif
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Account is disabled");
        }

        // Dans une application réelle, vous généreriez un JWT ici
        // Pour l'instant, on utilise un token simple (à remplacer par JWT)
        String token = generateSimpleToken(user);

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Enum::name).collect(Collectors.toList()))
                .message("Login successful")
                .build();
    }

    private String generateSimpleToken(User user) {
        // À remplacer par une vraie génération JWT
        return UUID.randomUUID().toString();
    }
    /**
     * Get user by ID
     */
    public UserResponseDTO getUserById(String id) {
        log.info("Fetching user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IDNotFoundException("User not found with ID: " + id));

        return mapToResponseDTO(user);
    }

    /**
     * Get user by username
     */
    public UserResponseDTO getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IDNotFoundException("User not found with username: " + username));

        return mapToResponseDTO(user);
    }

    /**
     * Get user by email
     */
    public UserResponseDTO getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IDNotFoundException("User not found with email: " + email));

        return mapToResponseDTO(user);
    }

    /**
     * Get all users
     */
    public List<UserResponseDTO> getAllUsers() {
        log.info("Fetching all users");

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update user
     */
    public UserResponseDTO updateUser(String id, UserRequestDTO request) {
        log.info("Updating user with ID: {}", id);

        // Find existing user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IDNotFoundException("User not found with ID: " + id));

        // Check if username is being changed and if it already exists
        if (!user.getUsername().equals(request.getUsername()) &&
                userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Check if email is being changed and if it already exists
        if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Update user fields
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setGender(request.getGender());
        user.setAge(request.getAge());

        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Update roles if provided
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            user.setRoles(request.getRoles().stream()
                    .map(User.Role::valueOf)
                    .collect(Collectors.toList()));
        }

        // Save updated user
        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", id);

        return mapToResponseDTO(updatedUser);
    }

    /**
     * Delete user
     */
    public void deleteUser(String id) {
        log.info("Deleting user with ID: {}", id);

        // Check if user exists
        if (!userRepository.existsById(id)) {
            throw new IDNotFoundException("User not found with ID: " + id);
        }

        // Delete user
        userRepository.deleteById(id);
        log.info("User deleted successfully: {}", id);
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String id) {
        return userRepository.existsById(id);
    }

    /**
     * Get total count of users
     */
    public long getTotalUsersCount() {
        return userRepository.count();
    }

    /**
     * Map User entity to UserResponseDTO
     */
    private UserResponseDTO mapToResponseDTO(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .gender(user.getGender())
                .age(user.getAge())
                .enabled(user.isEnabled())
                .accountNonExpired(user.isAccountNonExpired())
                .accountNonLocked(user.isAccountNonLocked())
                .credentialsNonExpired(user.isCredentialsNonExpired())
                .roles(user.getRoles().stream().map(Enum::name).collect(Collectors.toList()))
                .build();
    }
    /**
     * Envoyer un token de réinitialisation de mot de passe
     */
    public void sendResetToken(String email) {
        log.info("Sending reset token to email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No user found with email: " + email));

        // Générer un token
        String tokenText = generateToken();

        // Supprimer l'ancien token s'il existe
        Token existingToken = tokenRepository.findByUserEmail(email);
        if (existingToken != null) {
            tokenRepository.delete(existingToken);
        }

        // Créer et sauvegarder le nouveau token
        Token token = Token.builder()
                .tokenText(tokenText)
                .expiryDate(getExpirationDate())
                .user(user)
                .build();

        tokenRepository.save(token);

        // Envoyer l'email
        try {
            String subject = "Password Reset Request";
            String body = "<h2>Password Reset Token</h2>" +
                    "<p>Your reset token is: <strong>" + tokenText + "</strong></p>" +
                    "<p>This token will expire in 10 minutes.</p>" +
                    "<p>If you didn't request this, please ignore this email.</p>";

            mailService.sendEmail(user.getEmail(), subject, body);
            log.info("Reset token sent successfully to: {}", email);

        } catch (MessagingException e) {
            log.error("Failed to send email: {}", e.getMessage());
            throw new RuntimeException("Failed to send reset token email");
        }
    }

    /**
     * Vérifier la validité d'un token
     */
    public void verifyToken(VerifiedTokenRequest request) {
        log.info("Verifying token for email: {}", request.getEmail());

        Token token = tokenRepository.findByUserEmail(request.getEmail());

        if (token == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No token found for this email");
        }

        // Vérifier si le token a expiré
        Date now = new Date();
        if (now.after(token.getExpiryDate())) {
            tokenRepository.delete(token);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Token has expired. Please request a new one.");
        }

        // Vérifier si le token correspond
        if (!request.getTokenText().equals(token.getTokenText())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid token provided");
        }

        log.info("Token verified successfully for email: {}", request.getEmail());
    }

    /**
     * Réinitialiser le mot de passe
     */
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Resetting password for email: {}", request.getEmail());

        // Vérifier que les mots de passe correspondent
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Passwords do not match");
        }

        // Récupérer l'utilisateur
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found with email: " + request.getEmail()));

        // Récupérer et vérifier le token
        Token token = tokenRepository.findByUserEmail(request.getEmail());

        if (token == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No reset token found. Please request a new one.");
        }

        // Vérifier le token
        Date now = new Date();
        if (now.after(token.getExpiryDate())) {
            tokenRepository.delete(token);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Token has expired. Please request a new one.");
        }

        if (!request.getTokenText().equals(token.getTokenText())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid token provided");
        }

        // Mettre à jour le mot de passe
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Supprimer le token utilisé
        tokenRepository.delete(token);

        log.info("Password reset successfully for email: {}", request.getEmail());

        // Optionnel: Envoyer un email de confirmation
        try {
            String subject = "Password Reset Successful";
            String body = "<h2>Password Reset Successful</h2>" +
                    "<p>Your password has been successfully reset.</p>" +
                    "<p>If you didn't perform this action, please contact support immediately.</p>";

            mailService.sendEmail(user.getEmail(), subject, body);

        } catch (MessagingException e) {
            log.warn("Failed to send confirmation email: {}", e.getMessage());
        }
    }

    /**
     * Générer un token aléatoire
     */
    private String generateToken() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Obtenir la date d'expiration (10 minutes à partir de maintenant)
     */
    private Date getExpirationDate() {
        return new Date(System.currentTimeMillis() + 1000 * 60 * 10);
    }

}