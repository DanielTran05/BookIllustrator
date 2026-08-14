package dev.phu.gradion.book_illustrator.project.dto.response;

import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
import java.time.Instant;
import java.util.List;

public record ProjectResponse (
        Long id,
        String title,
        ProjectStatus status,
        Instant createdAt,
        Instant updatedAt,
        List<ProjectStepResponse> steps
){
}