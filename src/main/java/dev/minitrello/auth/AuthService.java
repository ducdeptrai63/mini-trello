package dev.minitrello.auth;

import dev.minitrello.common.ConflictException;
import dev.minitrello.user.User;
import dev.minitrello.user.UserRepository;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public UserResponse signup(SignupRequest request) {
    String email = request.email().trim().toLowerCase();

    if (userRepository.existsByEmail(email)) {
      throw new ConflictException("Email already exists");
    }

    String passwordHash = passwordEncoder.encode(request.password());

    User user = new User(email, passwordHash, request.displayName(), Instant.now());

    User savedUser = userRepository.save(user);

    return new UserResponse(savedUser.getId(), savedUser.getEmail(), savedUser.getDisplayName());
  }
}
