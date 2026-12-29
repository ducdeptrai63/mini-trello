package dev.minitrello.auth;

import dev.minitrello.common.ConflictException;
import dev.minitrello.common.UnauthorizedException;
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
  private final JwtService jwtService;

  public AuthService(
      UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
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

  public LoginResponse login(LoginRequest request) {
    String email = request.email().trim().toLowerCase();

    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new UnauthorizedException("Invalid email or password");
    }

    String accessToken = jwtService.createAccessToken(user.getId());

    return new LoginResponse(accessToken);
  }
}
