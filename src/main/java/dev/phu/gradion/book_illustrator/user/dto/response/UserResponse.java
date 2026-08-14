package dev.phu.gradion.book_illustrator.user.dto.response;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String email,
        Instant createdAt
) {
}