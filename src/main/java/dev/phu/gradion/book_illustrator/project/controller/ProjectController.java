package dev.phu.gradion.book_illustrator.project.controller;

import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.service.PipelineService;
import dev.phu.gradion.book_illustrator.project.dto.request.CreateProjectRequest;
import dev.phu.gradion.book_illustrator.project.dto.request.GenerateStepRequest;
import dev.phu.gradion.book_illustrator.project.dto.response.ProjectDetailResponse;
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
    ProjectService projectService;
    PipelineService pipelineService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request)
            throws Exception {
        return ResponseEntity.ok(
                projectService.createProject(1L, request)
        );
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {
        return ResponseEntity.ok(
                projectService.getProjects(1L)
        );
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailResponse> getProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(
                projectService.getProject(1L, projectId)
        );
    }

    //generate a step
    @PostMapping("/{projectId}/steps/{stepType}/generate")
    public ResponseEntity<Void> generateStep(
            @PathVariable Long projectId,
            @PathVariable PipelineStepType stepType,
            @RequestBody(required = false) GenerateStepRequest request
    ) {
        String customStyle = request != null
                ? request.customStyle()
                : null;
        pipelineService.generateStep(1L, projectId, stepType, customStyle);
        return ResponseEntity.accepted().build();
    }

}