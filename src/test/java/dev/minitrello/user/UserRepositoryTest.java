package dev.minitrello.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.utility.TestcontainersConfiguration;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class UserRepositoryTest {

  @Autowired private UserRepository userRepository;

  @Test
  void shouldSaveAndFindUserByEmail() {
    User user = new User("john@example.com", "hashed-password", "John", Instant.now());

    userRepository.saveAndFlush(user);

    Optional<User> foundUser = userRepository.findByEmail("john@example.com");

    assertThat(foundUser).isPresent();
    assertThat(foundUser.get().getEmail()).isEqualTo("john@example.com");
    assertThat(foundUser.get().getDisplayName()).isEqualTo("John");
    assertThat(foundUser.get().getId()).isNotNull();
  }

  @Test
  void shouldRejectDuplicateEmail() {
    User firstUser = new User("john@example.com", "hashed-password", "John", Instant.now());

    User secondUser =
        new User("john@example.com", "another-hashed-password", "John 2", Instant.now());

    userRepository.saveAndFlush(firstUser);

    assertThrows(
        DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(secondUser));
  }
}
