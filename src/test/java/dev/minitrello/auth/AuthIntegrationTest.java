package dev.minitrello.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.minitrello.TestcontainersConfiguration;
import dev.minitrello.user.User;
import dev.minitrello.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthIntegrationTest {

  private static final String SIGNUP_URL = "/api/v1/auth/signup";

  private static final String LOGIN_URL = "/api/v1/auth/login";

  @Autowired private MockMvc mockMvc;

  @Autowired private UserRepository userRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    userRepository.deleteAll();
  }

  @Test
  void signupWithValidRequestReturns201AndStoresHashedPassword() throws Exception {
    String email = "user@example.com";
    String password = "password123";

    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "password123",
                      "displayName": "John Doe"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.email").value(email))
        .andExpect(jsonPath("$.displayName").value("John Doe"))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.passwordHash").doesNotExist());

    User savedUser = userRepository.findByEmail(email).orElseThrow();

    assertThat(savedUser.getPasswordHash()).isNotEqualTo(password);
    assertThat(passwordEncoder.matches(password, savedUser.getPasswordHash())).isTrue();
  }

  @Test
  void signupWithDuplicateEmailInDifferentCaseReturns409() throws Exception {
    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "User@example.com",
                      "password": "password123",
                      "displayName": "John Doe"
                    }
                    """))
        .andExpect(status().isCreated());

    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "password456",
                      "displayName": "Jane Doe"
                    }
                    """))
        .andExpect(status().isConflict());
  }

  @Test
  void signupWithInvalidEmailReturns400ProblemDetails() throws Exception {
    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "invalid-email",
                      "password": "password123",
                      "displayName": "John Doe"
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void signupWithSevenCharacterPasswordReturns400ProblemDetails() throws Exception {
    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "1234567",
                      "displayName": "John Doe"
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void signupWithPasswordExceedingBcryptByteLimitReturns400ProblemDetails() throws Exception {

    String password = "ế".repeat(30);

    mockMvc
        .perform(
            post(SIGNUP_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "%s",
                      "displayName": "John Doe"
                    }
                    """
                        .formatted(password)))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void loginWithValidCredentialsReturns200AndAccessToken() throws Exception {
    String email = "user@example.com";
    String password = "password123";

    userRepository.save(
        new User(email, passwordEncoder.encode(password), "John Doe", java.time.Instant.now()));

    mockMvc
        .perform(
            post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.accessToken").isNotEmpty())
        .andExpect(jsonPath("$.email").doesNotExist())
        .andExpect(jsonPath("$.password").doesNotExist());
  }

  @Test
  void loginWithWrongPasswordReturns401() throws Exception {
    userRepository.save(
        new User(
            "user@example.com",
            passwordEncoder.encode("password123"),
            "John Doe",
            java.time.Instant.now()));

    mockMvc
        .perform(
            post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "user@example.com",
                      "password": "wrongpassword"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Invalid email or password"));
  }

  @Test
  void loginWithUnknownEmailReturns401() throws Exception {
    mockMvc
        .perform(
            post(LOGIN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "email": "unknown@example.com",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Invalid email or password"));
  }
}
