package dev.phu.gradion.book_illustrator.project.service;

import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.repository.PipelineStepRepository;
import dev.phu.gradion.book_illustrator.project.dto.request.CreateProjectRequest;
import dev.phu.gradion.book_illustrator.project.dto.response.ProjectResponse;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
import dev.phu.gradion.book_illustrator.project.repository.ProjectRepository;
import dev.phu.gradion.book_illustrator.storage.service.FileStorageService;
import dev.phu.gradion.book_illustrator.user.entity.User;
import dev.phu.gradion.book_illustrator.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
@Slf4j
public class ProjectService {
    ProjectRepository projectRepository;
    UserRepository userRepository;
    PipelineStepRepository pipelineStepRepository;

    FileStorageService fileStorageService;

    @Transactional      //van de: rollback .txt van con,
    public ProjectResponse createProject(Long userId, CreateProjectRequest request) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project p = Project.builder()
                .user(user)
                .title(request.title())
                .bookTextPath("") // will be updated after saving the book
                .status(ProjectStatus.DRAFT)
                .build();

        projectRepository.save(p);

        String bookPath = fileStorageService.saveBook(p.getId(), request.bookText());
        log.info("Book saved at path: {}", bookPath);
        p.setBookTextPath(bookPath);

        List<PipelineStep> steps = Arrays.stream(PipelineStepType.values())
                .map(type -> PipelineStep.builder()
                        .project(p)
                        .stepType(type)
                        .status(PipelineStepStatus.PENDING)
                        .build())
                .toList();

        pipelineStepRepository.saveAll(steps);

        return new ProjectResponse(p.getId(), p.getTitle(), p.getStatus(), p.getCreatedAt(), p.getUpdatedAt());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects(Long userId) {
        // TODO
        return null;
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long userId, Long projectId) {
        // TODO
        return null;
    }

    @Transactional
    public void deleteProject(Long userId, Long projectId) {
        // TODO
    }
}
