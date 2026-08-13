package dev.phu.gradion.book_illustrator.project.dto.response;

import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
import java.time.Instant;

public record ProjectResponse (
        Long id,
        String title,
        ProjectStatus status,
        Instant createdAt,
        Instant updatedAt
){
}
