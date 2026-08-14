package dev.phu.gradion.book_illustrator.storage.service.controller;

import dev.phu.gradion.book_illustrator.project.entity.Chapter;
import dev.phu.gradion.book_illustrator.project.entity.Character;
import dev.phu.gradion.book_illustrator.project.repository.ChapterRepository;
import dev.phu.gradion.book_illustrator.project.repository.CharacterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final CharacterRepository characterRepository;
    private final ChapterRepository chapterRepository;

    @GetMapping("/portraits/{id}")
    public ResponseEntity<Resource> getPortrait(@PathVariable Long id) {
        Character character = characterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Character not found"));
        
        Path path = Paths.get("data", "projects", String.valueOf(character.getProject().getId()), "portraits", id + ".png");
        Resource resource = new FileSystemResource(path);
        
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }

    @GetMapping("/illustrations/{id}")
    public ResponseEntity<Resource> getIllustration(@PathVariable Long id) {
        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Chapter not found"));
        
        Path path = Paths.get("data", "projects", String.valueOf(chapter.getProject().getId()), "illustrations", id + ".png");
        Resource resource = new FileSystemResource(path);
        
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }
}