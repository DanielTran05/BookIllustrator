package dev.phu.gradion.book_illustrator.project.dto.response;

public record ChapterResponse(
        Long id,
        String name,
        String prompt,
        String illustrationPath
) {
}