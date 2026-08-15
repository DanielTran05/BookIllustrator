package dev.phu.gradion.book_illustrator.pipeline.service;

import dev.phu.gradion.book_illustrator.gemini.service.GeminiService;
import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.repository.PipelineStepRepository;
import dev.phu.gradion.book_illustrator.project.dto.response.CharacterGenerationResult;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import dev.phu.gradion.book_illustrator.project.repository.ChapterRepository;
import dev.phu.gradion.book_illustrator.project.repository.CharacterRepository;
import dev.phu.gradion.book_illustrator.project.repository.ProjectRepository;
import dev.phu.gradion.book_illustrator.storage.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PipelineServiceTest {

    @Mock
    private PipelineStepRepository pipelineStepRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CharacterRepository characterRepository;

    @Mock
    private ChapterRepository chapterRepository;

    @Mock
    private GeminiService geminiService;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private PipelineService pipelineService;

    @Test
    void shouldRejectCharactersWhenStyleIsNotSucceeded() {
        Long userId = 1L;
        Long projectId = 10L;

        Project project = mock(Project.class);

        PipelineStep charactersStep = PipelineStep.builder()
                .stepType(PipelineStepType.CHARACTERS)
                .status(PipelineStepStatus.PENDING)
                .build();

        PipelineStep styleStep = PipelineStep.builder()
                .stepType(PipelineStepType.STYLE)
                .status(PipelineStepStatus.PENDING)
                .build();

        when(projectRepository.findByIdAndUserId(projectId, userId))
                .thenReturn(Optional.of(project));

        // startStep dùng query ForUpdate để lấy step hiện tại
        when(pipelineStepRepository.findByProjectIdAndStepTypeForUpdate(projectId, PipelineStepType.CHARACTERS))
                .thenReturn(Optional.of(charactersStep));

        // validatePreviousStep dùng query thông thường để kiểm tra step trước (STYLE)
        when(pipelineStepRepository.findByProjectIdAndStepType(projectId, PipelineStepType.STYLE))
                .thenReturn(Optional.of(styleStep));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> pipelineService.startStep(userId, projectId, PipelineStepType.CHARACTERS)
        );

        assertTrue(exception.getMessage().contains("Previous step must be completed before running CHARACTERS"));
        verify(pipelineStepRepository, never()).save(charactersStep);
    }

    @Test
    void shouldRejectStepWhenAlreadyRunning() {
        Long userId = 1L;
        Long projectId = 10L;

        Project project = mock(Project.class);

        PipelineStep step = PipelineStep.builder()
                .stepType(PipelineStepType.STYLE)
                .status(PipelineStepStatus.RUNNING)
                .startedAt(Instant.now().minus(Duration.ofMinutes(5)))
                .build();

        when(projectRepository.findByIdAndUserId(projectId, userId))
                .thenReturn(Optional.of(project));

        when(pipelineStepRepository
                .findByProjectIdAndStepTypeForUpdate(
                        projectId,
                        PipelineStepType.STYLE
                ))
                .thenReturn(Optional.of(step));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> pipelineService.startStep(
                        userId,
                        projectId,
                        PipelineStepType.STYLE
                )
        );

        assertEquals("Step STYLE is already running",
                exception.getMessage()
        );

        verify(pipelineStepRepository, never()).save(step);
    }

    @Test
    void shouldAllowRetryWhenStepFailed() {
        Long userId = 1L;
        Long projectId = 10L;

        Project project = mock(Project.class);

        PipelineStep failedStep = PipelineStep.builder()
                .stepType(PipelineStepType.STYLE)
                .status(PipelineStepStatus.FAILED)
                .errorMessage("Gemini timeout")
                .build();

        when(projectRepository.findByIdAndUserId(projectId, userId))
                .thenReturn(Optional.of(project));

        when(pipelineStepRepository.findByProjectIdAndStepTypeForUpdate(projectId, PipelineStepType.STYLE))
                .thenReturn(Optional.of(failedStep));

        // Chạy startStep để retry
        pipelineService.startStep(userId, projectId, PipelineStepType.STYLE);

        // Kiểm tra State chuyển sang RUNNING và xóa errorMessage cũ
        assertEquals(PipelineStepStatus.RUNNING, failedStep.getStatus());
        assertNull(failedStep.getErrorMessage());

        verify(pipelineStepRepository).save(failedStep);
    }

    @Test
    void shouldCompleteCharactersAndMoveToPortraits() {
        Long projectId = 10L;

        Project project = mock(Project.class);

        CharacterGenerationResult result = new CharacterGenerationResult(
                "Arthur",
                "A tall knight with dark hair."
        );

        PipelineStep charactersStep = PipelineStep.builder()
                .stepType(PipelineStepType.CHARACTERS)
                .status(PipelineStepStatus.RUNNING)
                .build();

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        when(pipelineStepRepository.findByProjectIdAndStepType(projectId, PipelineStepType.CHARACTERS))
                .thenReturn(Optional.of(charactersStep));

        pipelineService.completeCharactersStep(projectId, List.of(result), "interaction-2");

        // Xác nhận lưu character vào DB
        verify(characterRepository).saveAll(anyList());

        // Xác nhận cập nhật Project
        verify(project).setInteractionId("interaction-2");
        verify(project).setCurrentStep(PipelineStepType.PORTRAITS);
        verify(projectRepository).save(project);

        // Xác nhận Step chuyển sang SUCCEEDED
        assertEquals(PipelineStepStatus.SUCCEEDED, charactersStep.getStatus());
        verify(pipelineStepRepository).save(charactersStep);
    }

    @Test
    void shouldRejectMoreThanTwoCharacters() {
        Long projectId = 10L;

        List<CharacterGenerationResult> results = List.of(
                new CharacterGenerationResult("A", "Prompt A"),
                new CharacterGenerationResult("B", "Prompt B"),
                new CharacterGenerationResult("C", "Prompt C")
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> pipelineService.completeCharactersStep(projectId, results, "interaction-2")
        );

        assertEquals("Gemini returned more than 2 characters", exception.getMessage());
        verifyNoInteractions(characterRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void shouldRecoverStaleRunningStepAndAllowRetry() {
        Long userId = 1L;
        Long projectId = 10L;

        Project project = mock(Project.class);

        PipelineStep staleStep = PipelineStep.builder()
                .stepType(PipelineStepType.STYLE)
                .status(PipelineStepStatus.RUNNING)
                .startedAt(Instant.now().minus(Duration.ofMinutes(20)))
                .errorMessage(null)
                .build();

        when(projectRepository.findByIdAndUserId(projectId, userId))
                .thenReturn(Optional.of(project));

        when(pipelineStepRepository
                .findByProjectIdAndStepTypeForUpdate(
                        projectId,
                        PipelineStepType.STYLE
                ))
                .thenReturn(Optional.of(staleStep));

        pipelineService.startStep(
                userId,
                projectId,
                PipelineStepType.STYLE
        );

        // Stale execution phải được recover và cho phép retry
        assertEquals(
                PipelineStepStatus.RUNNING,
                staleStep.getStatus()
        );

        assertNull(staleStep.getErrorMessage());

        assertTrue(staleStep.getStartedAt()
                .isAfter(Instant.now().minus(Duration.ofSeconds(5)))
        );

        assertNull(staleStep.getCompletedAt());

        verify(pipelineStepRepository, times(2)).save(staleStep);
    }


}