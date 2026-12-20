package dev.minitrello.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TestExceptionController {
  @GetMapping("/test/conflict")
  void conflict() {
    throw new ConflictException("Resource already exists");
  }

  @GetMapping("/test/unauthorized")
  void unauthorized() {
    throw new UnauthorizedException("Authentication required");
  }
}
