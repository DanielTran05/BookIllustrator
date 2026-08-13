package dev.phu.gradion.book_illustrator.project.controller;

import dev.phu.gradion.book_illustrator.project.dto.request.CreateProjectRequest;
import dev.phu.gradion.book_illustrator.project.dto.response.ProjectResponse;
import dev.phu.gradion.book_illustrator.project.service.ProjectService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) throws Exception {
        // TODO currentUserId
        return ResponseEntity.ok(
                projectService.createProject(1L, request)
        );
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {
        // TODO currentUserId
        return ResponseEntity.ok(
                projectService.getProjects(1L)
        );
    }

}