package dev.phu.gradion.book_illustrator.pipeline.service;

import dev.phu.gradion.book_illustrator.gemini.dto.GeminiInteractionDto;
import dev.phu.gradion.book_illustrator.gemini.service.GeminiService;
import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.pipeline.repository.PipelineStepRepository;
import dev.phu.gradion.book_illustrator.project.dto.response.ChapterGenerationResult;
import dev.phu.gradion.book_illustrator.project.dto.response.CharacterGenerationResult;
import dev.phu.gradion.book_illustrator.project.entity.Character;
import dev.phu.gradion.book_illustrator.project.entity.Chapter;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
import dev.phu.gradion.book_illustrator.project.repository.CharacterRepository;
import dev.phu.gradion.book_illustrator.project.repository.ChapterRepository;
import dev.phu.gradion.book_illustrator.project.repository.ProjectRepository;
import dev.phu.gradion.book_illustrator.storage.service.FileStorageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PipelineService {

    PipelineStepRepository pipelineStepRepository;
    ProjectRepository projectRepository;
    CharacterRepository characterRepository;
    ChapterRepository chapterRepository;

    GeminiService geminiService;
    FileStorageService fileStorageService;

    static Duration STALE_STEP_TIMEOUT = Duration.ofMinutes(10);

    @Autowired
    @Lazy
    @NonFinal
    PipelineService self;

    // =========================================================
    // 1. ORCHESTRATION
    // =========================================================

    public void generateStep(Long userId, Long projectId, PipelineStepType stepType, String customStyle) {
        self.startStep(userId, projectId, stepType);
        self.processStepAsync(projectId, stepType, customStyle);
    }

    @Async
    public void processStepAsync(Long projectId, PipelineStepType stepType, String customStyle) {
        log.info("Starting pipeline step. project={}, step={}", projectId, stepType);
        try {
            switch (stepType) {
                case STYLE -> processStyle(projectId, customStyle);
                case CHARACTERS -> processCharacters(projectId);
                case PORTRAITS -> processPortraits(projectId);
                case CHAPTERS -> processChapters(projectId);
                case ILLUSTRATIONS -> processIllustrations(projectId);
            }
            log.info("Pipeline step completed. project={}, step={}", projectId, stepType);
        } catch (Exception e) {
            log.error("Pipeline step failed. project={}, step={}", projectId, stepType, e);
            self.failStep(projectId, stepType, getErrorMessage(e));
        }
    }

    private String getErrorMessage(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    // =========================================================
    // 2. STEP PROCESSING GEMINI
    // =========================================================

    private void processStyle(Long projectId, String customStyle) {
        Project project = projectRepository.findById(projectId).orElseThrow();

        String bookText = geminiService.readBook(project.getBookTextPath());

        GeminiInteractionDto.InteractionResult result = geminiService
                .generateStyle(bookText, customStyle);

        self.completeStyleStep(projectId, result.text(), result.interactionId());
    }

    private void processCharacters(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        if (project.getInteractionId() == null) throw new IllegalStateException("Missing Gemini interaction context");

        GeminiInteractionDto.InteractionResult result = geminiService.generateCharacters(project.getInteractionId());
        List<CharacterGenerationResult> characters = geminiService.parseCharacters(result.text());
        self.completeCharactersStep(projectId, characters, result.interactionId());
    }

    private void processPortraits(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);

        if (characters.isEmpty()) throw new IllegalStateException("No characters found");

        for (Character character : characters) {
            if (character.getPortraitPath() != null) {
                continue;
            }

            byte[] image = geminiService.generatePortrait(character.getPrompt(), project.getStylePrompt());
            fileStorageService.savePortrait(project.getId(), character.getId(), image);
            String apiPath = "/api/images/portraits/" + character.getId();
            character.setPortraitPath(apiPath);
            characterRepository.save(character);
        }
        self.completePortraitsStep(projectId);
    }

    private void processChapters(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        if (project.getInteractionId() == null) throw new IllegalStateException("Missing Gemini interaction context");

        GeminiInteractionDto.InteractionResult result = geminiService.generateChapter(project.getInteractionId());
        List<ChapterGenerationResult> chapters = geminiService.parseChapters(result.text());
        self.completeChaptersStep(projectId, chapters, result.interactionId());
    }

    private void processIllustrations(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);
        List<Chapter> chapters = chapterRepository.findAllByProjectIdOrderById(projectId);

        if (chapters.isEmpty() || characters.isEmpty()) throw new IllegalStateException("Missing characters or chapters");

        for (Chapter chapter : chapters) {
            if (chapter.getIllustrationPath() != null) {
                continue;
            }

            StringBuilder finalPromptBuilder = new StringBuilder();
            finalPromptBuilder.append("Create one children's storybook scene illustration.\n\nScene:\n");
            finalPromptBuilder.append(chapter.getPrompt());
            finalPromptBuilder.append("\n\nOverall visual style:\n");
            finalPromptBuilder.append(project.getStylePrompt());
            finalPromptBuilder.append("\n\nCharacter references:\n");

            for (Character character : characters) {
                finalPromptBuilder.append("\n- ").append(character.getName()).append(": ").append(character.getPrompt());
            }

            // Gửi bản tổng hợp này vào hàm sinh ảnh
            byte[] image = geminiService.generateIllustration(project.getStylePrompt(), characters, finalPromptBuilder.toString());

            fileStorageService.saveIllustration(project.getId(), chapter.getId(), image);
            String apiPath = "/api/images/illustrations/" + chapter.getId();
            chapter.setIllustrationPath(apiPath);
            chapterRepository.save(chapter);
        }
        self.completeFinalStep(projectId, PipelineStepType.ILLUSTRATIONS);
    }

    // =========================================================
    // 3. STATE MANAGEMENT
    // =========================================================

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void startStep(Long userId, Long projectId, PipelineStepType stepType) {
        Project project = projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found or access denied"));
        log.info("Project: {}", project.getId());

        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepTypeForUpdate(projectId, stepType)
                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));
        validatePreviousStep(projectId, stepType);

        if (step.getStatus() == PipelineStepStatus.RUNNING) {
            Instant startedAt = step.getStartedAt();

            if (startedAt != null && startedAt.isBefore(Instant.now().minus(STALE_STEP_TIMEOUT))) {

                log.warn("Recovering stale step. project={}, step={}", projectId, stepType);

                step.setStatus(PipelineStepStatus.FAILED);
                step.setErrorMessage("Previous execution timed out. Retry is allowed.");
                step.setCompletedAt(Instant.now());
                pipelineStepRepository.save(step);

            } else {
                throw new IllegalStateException("Step " + stepType + " is already running");
            }
        }

        if (step.getStatus() == PipelineStepStatus.SUCCEEDED) {
            throw new IllegalStateException("Step " + stepType + " has already completed");
        }

        step.setStatus(PipelineStepStatus.RUNNING);
        step.setStartedAt(Instant.now());
        step.setCompletedAt(null);
        step.setErrorMessage(null);
        pipelineStepRepository.save(step);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeStyleStep(Long projectId, String styleResult, String interactionId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStylePrompt(styleResult);
        project.setInteractionId(interactionId); // Cập nhật Interaction ID
        project.setCurrentStep(PipelineStepType.CHARACTERS);
        project.setStatus(ProjectStatus.IN_PROGRESS);
        projectRepository.save(project);
        markStepSucceeded(projectId, PipelineStepType.STYLE);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeCharactersStep(Long projectId, List<CharacterGenerationResult> results, String interactionId) {
        if (results.size() > 2) throw new IllegalStateException("Gemini returned more than 2 characters");
        Project project = projectRepository.findById(projectId).orElseThrow();

        List<Character> characters = results.stream().map(result -> Character.builder()
                .project(project).name(result.name()).prompt(result.prompt()).build()).toList();
        characterRepository.saveAll(characters);

        project.setInteractionId(interactionId); // Cập nhật Interaction ID
        project.setCurrentStep(PipelineStepType.PORTRAITS);
        projectRepository.save(project);
        markStepSucceeded(projectId, PipelineStepType.CHARACTERS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completePortraitsStep(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setCurrentStep(PipelineStepType.CHAPTERS);
        projectRepository.save(project);
        markStepSucceeded(projectId, PipelineStepType.PORTRAITS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeChaptersStep(Long projectId, List<ChapterGenerationResult> results, String interactionId) {
        if (results.size() > 1) throw new IllegalStateException("Gemini returned more than 1 chapter");
        Project project = projectRepository.findById(projectId).orElseThrow();

        List<Chapter> chapters = results.stream().map(result -> Chapter.builder()
                .project(project).name(result.name()).prompt(result.prompt()).build()).toList();
        chapterRepository.saveAll(chapters);

        project.setInteractionId(interactionId); // Cập nhật Interaction ID
        project.setCurrentStep(PipelineStepType.ILLUSTRATIONS);
        projectRepository.save(project);
        markStepSucceeded(projectId, PipelineStepType.CHAPTERS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeFinalStep(Long projectId, PipelineStepType stepType) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType).orElseThrow();
        step.setStatus(PipelineStepStatus.SUCCEEDED);
        step.setCompletedAt(Instant.now());
        step.setErrorMessage(null);
        pipelineStepRepository.save(step);

        Project project = projectRepository.findById(projectId).orElseThrow();
        project.setStatus(ProjectStatus.DONE);
        project.setCurrentStep(null);
        projectRepository.save(project);
    }

    private void markStepSucceeded(Long projectId, PipelineStepType stepType) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType).orElseThrow();
        step.setStatus(PipelineStepStatus.SUCCEEDED);
        step.setCompletedAt(Instant.now());
        step.setErrorMessage(null);
        pipelineStepRepository.save(step);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failStep(Long projectId, PipelineStepType stepType, String errorMessage) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType).orElseThrow();
        step.setStatus(PipelineStepStatus.FAILED);
        step.setErrorMessage(errorMessage);
        step.setCompletedAt(Instant.now());
        pipelineStepRepository.save(step);
    }

    // =========================================================
    // 4. VALIDATION
    // =========================================================

    private void validatePreviousStep(Long projectId, PipelineStepType currentStep) {
        if (currentStep == PipelineStepType.STYLE) return;
        PipelineStepType previousStep = getPreviousStep(currentStep);
        PipelineStep previous = pipelineStepRepository.findByProjectIdAndStepType(projectId, previousStep)
                .orElseThrow(() -> new IllegalArgumentException("Previous step not found"));
        if (previous.getStatus() != PipelineStepStatus.SUCCEEDED) {
            throw new IllegalStateException("Previous step must be completed before running " + currentStep);
        }
    }

    private PipelineStepType getPreviousStep(PipelineStepType stepType) {
        return switch (stepType) {
            case STYLE -> null;
            case CHARACTERS -> PipelineStepType.STYLE;
            case PORTRAITS -> PipelineStepType.CHARACTERS;
            case CHAPTERS -> PipelineStepType.PORTRAITS;
            case ILLUSTRATIONS -> PipelineStepType.CHAPTERS;
        };
    }
}