package dev.phu.gradion.book_illustrator.project.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateProjectRequest (
    @NotBlank(message = "Title is required")
    String title,

    @NotBlank(message = "Book text is required")
    String bookText
){}
