package dev.phu.gradion.book_illustrator.project.dto.response;

public record CharacterResponse(
        Long id,
        String name,
        String prompt,
        String portraitPath
) {
}