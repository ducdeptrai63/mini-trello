package dev.minitrello.auth;

import java.util.UUID;

public record UserResponse(UUID id, String email, String displayName) {}
