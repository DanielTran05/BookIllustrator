package dev.phu.gradion.book_illustrator.project.controller;

import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.service.PipelineService;
import dev.phu.gradion.book_illustrator.project.dto.request.CreateProjectRequest;
import dev.phu.gradion.book_illustrator.project.dto.request.GenerateStepRequest;
import dev.phu.gradion.book_illustrator.project.dto.response.ProjectDetailResponse;
import dev.phu.gradion.book_illustrator.project.dto.response.ProjectResponse;
import dev.phu.gradion.book_illustrator.project.service.ProjectService;
import dev.phu.gradion.book_illustrator.user.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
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
    SessionService sessionService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request
            , HttpServletRequest httpRequest) throws Exception {

        long userId = sessionService.getCurrentUserId(httpRequest);

        return ResponseEntity.ok(
                projectService.createProject(userId, request)
        );
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects(HttpServletRequest httpRequest) {
        long userId = sessionService.getCurrentUserId(httpRequest);

        return ResponseEntity.ok(
                projectService.getProjects(userId)
        );
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailResponse> getProject(@PathVariable Long projectId, HttpServletRequest httpRequest) {
        long userId = sessionService.getCurrentUserId(httpRequest);

        return ResponseEntity.ok(
                projectService.getProject(userId, projectId)
        );
    }

    //generate a step
    @PostMapping("/{projectId}/steps/{stepType}/generate")
    public ResponseEntity<Void> generateStep(
            @PathVariable Long projectId,
            @PathVariable PipelineStepType stepType,
            @RequestBody(required = false) GenerateStepRequest request,
            HttpServletRequest httpRequest) {

        long userId = sessionService.getCurrentUserId(httpRequest);

        String customStyle = request != null
                ? request.customStyle()
                : null;
        pipelineService.generateStep(userId, projectId, stepType, customStyle);
        return ResponseEntity.accepted().build();
    }

}