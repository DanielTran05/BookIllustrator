package dev.phu.gradion.book_illustrator.project.service;

import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.repository.PipelineStepRepository;
import dev.phu.gradion.book_illustrator.project.dto.request.CreateProjectRequest;
import dev.phu.gradion.book_illustrator.project.dto.response.*;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
import dev.phu.gradion.book_illustrator.project.repository.ChapterRepository;
import dev.phu.gradion.book_illustrator.project.repository.CharacterRepository;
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
    ChapterRepository chapterRepository;
    CharacterRepository characterRepository;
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

        return new ProjectResponse(p.getId(), p.getTitle(), p.getStatus(), p.getCreatedAt(), p.getUpdatedAt(), null);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects(Long userId) {
        List<Project> allProjects = projectRepository.findAllByUserIdOrderByCreatedAtDesc(userId);

        return allProjects.stream()
                .map(p -> {
                    List<ProjectStepResponse> stepResponses = p.getPipelineSteps().stream()
                            .map(s -> new ProjectStepResponse(s.getStepType(), s.getStatus(), s.getErrorMessage()))
                            .toList();

                    return new ProjectResponse(
                            p.getId(),
                            p.getTitle(),
                            p.getStatus(),
                            p.getCreatedAt(),
                            p.getUpdatedAt(),
                            stepResponses
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDetailResponse getProject(Long userId, Long projectId) {

        Project project = projectRepository
                .findByIdAndUserId(projectId, userId)
                .orElseThrow(() ->new IllegalArgumentException("Project not found or access denied"));

        List<ProjectStepResponse> steps = pipelineStepRepository.findAllByProjectIdOrderById(projectId)
                        .stream()
                        .map(step -> new ProjectStepResponse(
                                step.getStepType(),
                                step.getStatus(),
                                step.getErrorMessage()
                        ))
                        .toList();

        List<CharacterResponse> characters =characterRepository.findAllByProjectIdOrderById(projectId)
                        .stream()
                        .map(character -> new CharacterResponse(
                                character.getId(),
                                character.getName(),
                                character.getPrompt(),
                                character.getPortraitPath()
                        ))
                        .toList();

        List<ChapterResponse> chapters = chapterRepository
                        .findAllByProjectIdOrderById(projectId)
                        .stream()
                        .map(chapter -> new ChapterResponse(
                                chapter.getId(),
                                chapter.getName(),
                                chapter.getPrompt(),
                                chapter.getIllustrationPath()
                        ))
                        .toList();

        String bookText = fileStorageService.readBook(project.getBookTextPath());

        return new ProjectDetailResponse(
                project.getId(),
                project.getTitle(),
                project.getStatus(),
                bookText,
                project.getCreatedAt(),
                project.getUpdatedAt(),
                project.getStylePrompt(),
                project.getInteractionId(),
                characters,
                chapters,
                steps
        );
    }

    @Transactional
    public void deleteProject(Long userId, Long projectId) {
        // TODO
    }
}
