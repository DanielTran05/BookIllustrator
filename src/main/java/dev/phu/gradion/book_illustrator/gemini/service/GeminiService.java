package dev.phu.gradion.book_illustrator.gemini.service;

import dev.phu.gradion.book_illustrator.project.entity.Character;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
@Slf4j
public class GeminiService {
    public byte[] generatePortrait(
            Project project,
            Character character
    ) {
        return null;
    }
}
