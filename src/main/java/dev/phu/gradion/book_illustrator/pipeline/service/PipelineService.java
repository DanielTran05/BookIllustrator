//
//
//
//package dev.phu.gradion.book_illustrator.pipeline.service;
//
//import dev.phu.gradion.book_illustrator.gemini.service.GeminiService;
//import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
//import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
//import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
//import dev.phu.gradion.book_illustrator.pipeline.repository.PipelineStepRepository;
//import dev.phu.gradion.book_illustrator.project.dto.response.CharacterGenerationResult;
//import dev.phu.gradion.book_illustrator.project.entity.Character;
//import dev.phu.gradion.book_illustrator.project.entity.Project;
//import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;
//import dev.phu.gradion.book_illustrator.project.repository.CharacterRepository;
//import dev.phu.gradion.book_illustrator.project.repository.ProjectRepository;
//import dev.phu.gradion.book_illustrator.storage.service.FileStorageService;
//import lombok.AccessLevel;
//import lombok.RequiredArgsConstructor;
//import lombok.experimental.FieldDefaults;
//import lombok.experimental.NonFinal;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Lazy;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Propagation;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
//@Slf4j
//public class PipelineService {
//
//    PipelineStepRepository pipelineStepRepository;
//    ProjectRepository projectRepository;
//    CharacterRepository characterRepository;
//
//    GeminiService geminiService;
//    FileStorageService fileStorageService;
//
//    @Autowired
//    @Lazy
//    @NonFinal
//    PipelineService self;
//
//    // =========================================================
//    // 1. ORCHESTRATION
//    // =========================================================
//
//    public void generateStep( Long userId, Long projectId, PipelineStepType stepType, String customStyle){
//
//        self.startStep(userId, projectId, stepType);
//        self.processStepAsync(projectId, stepType, customStyle);
//    }
//
//    @Async
//    public void processStepAsync(Long projectId, PipelineStepType stepType, String customStyle){
//        log.info("Starting pipeline step. project={}, step={}", projectId, stepType);
//
//        try {
//            switch (stepType) {
//                case STYLE -> processStyle(projectId, customStyle);
//
//                case CHARACTERS -> processCharacters(projectId);
//
//
//                case PORTRAITS -> processPortraits(projectId);
//
//                case CHAPTERS -> processChapters(projectId);
//
//                case ILLUSTRATIONS ->
//                        throw new UnsupportedOperationException(
//                                "Step not implemented yet: " + stepType
//                        );
//            }
//
//            log.info("Pipeline step completed. project={}, step={}", projectId, stepType);
//
//        } catch (Exception e) {
//            log.error("Pipeline step failed. project={}, step={}", projectId, stepType, e);
//
//            self.failStep(projectId, stepType, e.getMessage()
//            );
//        }
//    }
//
//    // =========================================================
//    // 2. STEP PROCESSING
//    // =========================================================
//
//    private void processStyle(Long projectId,  String customStyle) throws InterruptedException {
//        String styleResult = geminiFakeGenerateStyle(customStyle);
//
//        self.completeStyleStep(projectId, styleResult);
//    }
//
//    private void processCharacters(Long projectId) throws InterruptedException {
//        Project project = projectRepository
//                .findById(projectId)
//                .orElseThrow(() ->new IllegalArgumentException("Project not found"));
//
//        List<CharacterGenerationResult> results =geminiFakeGenerateCharacters(project.getStylePrompt());
//
//        self.completeCharactersStep(
//                projectId,
//                results
//        );
//    }
//
//    private void processPortraits(Long projectId) throws InterruptedException {
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
//
//        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);
//
//        if (characters.isEmpty()) {
//            throw new IllegalStateException("No characters found");
//        }
//
//        for (Character character : characters) {
//            // Thay vì gọi GeminiService ngay, ta dùng hàm giả lập
//            generatePortraitMock(project, character);
//        }
//
//        // BỔ SUNG: Chuyển state sang SUCCEEDED và nhảy qua CHAPTERS
//        self.completePortraitsStep(projectId);
//    }
//
//    // =========================================================
//    // 3. STATE MANAGEMENT
//    // =========================================================
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void startStep(Long userId, Long projectId, PipelineStepType stepType) {
//        Project project = projectRepository.findByIdAndUserId(projectId, userId)
//                .orElseThrow(() ->new IllegalArgumentException("Project not found or access denied"));
//        log.info("project: {}", project.getId());
//
//        PipelineStep step = pipelineStepRepository
//                .findByProjectIdAndStepType(projectId, stepType)
//                .orElseThrow(() ->new IllegalArgumentException("Pipeline step not found"));
//
//        validatePreviousStep(projectId, stepType);
//
//        if (step.getStatus() == PipelineStepStatus.RUNNING) {
//            throw new IllegalStateException(
//                    "This step is already running"
//            );
//        }
//
//        if (step.getStatus() == PipelineStepStatus.SUCCEEDED) {
//            throw new IllegalStateException(
//                    "This step has already completed"
//            );
//        }
//
//        step.setStatus(PipelineStepStatus.RUNNING);
//        step.setStartedAt(Instant.now());
//        step.setCompletedAt(null);
//        step.setErrorMessage(null);
//    }
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void completeStyleStep(Long projectId, String styleResult) {
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() ->new IllegalArgumentException("Project not found"));
//
//        project.setStylePrompt(styleResult);
//        project.setCurrentStep(PipelineStepType.CHARACTERS);
//        project.setStatus(ProjectStatus.IN_PROGRESS);
//
//        markStepSucceeded(projectId, PipelineStepType.STYLE);
//    }
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void completeCharactersStep(Long projectId, List<CharacterGenerationResult> results) {
//        if (results.size() > 2) {
//            throw new IllegalStateException(
//                    "Gemini returned more than 2 characters"
//            );
//        }
//
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() ->new IllegalArgumentException("Project not found"));
//
//        List<Character> characters = results.stream()
//                .map(result -> Character.builder()
//                        .project(project)
//                        .name(result.name())
//                        .prompt(result.prompt())
//                        .build())
//                .toList();
//
//        characterRepository.saveAll(characters);
//
//        project.setCurrentStep(PipelineStepType.PORTRAITS);
//        projectRepository.save(project);
//
//        markStepSucceeded(projectId, PipelineStepType.CHARACTERS);
//    }
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void completePortraitsStep(Long projectId) {
//        Project project = projectRepository.findById(projectId)
//                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
//
//        // Nhảy sang bước tiếp theo
//        project.setCurrentStep(PipelineStepType.CHAPTERS);
//
//        markStepSucceeded(projectId, PipelineStepType.PORTRAITS);
//    }
//
//    private void markStepSucceeded(Long projectId, PipelineStepType stepType) {
//        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
//                .orElseThrow(() ->new IllegalArgumentException("Pipeline step not found"));
//
//        step.setStatus(PipelineStepStatus.SUCCEEDED);
//        step.setCompletedAt(Instant.now());
//        step.setErrorMessage(null);
//
//        pipelineStepRepository.save(step);
//    }
//
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void failStep(Long projectId, PipelineStepType stepType, String errorMessage) {
//        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
//                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));
//
//        step.setStatus(PipelineStepStatus.FAILED);
//        step.setErrorMessage(errorMessage);
//        step.setCompletedAt(Instant.now());
//    }
//
//    // =========================================================
//    // 4. VALIDATION
//    // =========================================================
//
//    private void validatePreviousStep(Long projectId, PipelineStepType currentStep
//    ) {
//        if (currentStep == PipelineStepType.STYLE) {
//            return;
//        }
//
//        PipelineStepType previousStep =
//                getPreviousStep(currentStep);
//
//        PipelineStep previous =
//                pipelineStepRepository
//                        .findByProjectIdAndStepType(
//                                projectId,
//                                previousStep
//                        )
//                        .orElseThrow(() ->
//                                new IllegalArgumentException(
//                                        "Previous step not found"
//                                ));
//
//        if (previous.getStatus()
//                != PipelineStepStatus.SUCCEEDED) {
//
//            throw new IllegalStateException(
//                    "Previous step must be completed before running "
//                            + currentStep
//            );
//        }
//    }
//
//    private PipelineStepType getPreviousStep(
//            PipelineStepType stepType
//    ) {
//        return switch (stepType) {
//            case STYLE -> null;
//            case CHARACTERS -> PipelineStepType.STYLE;
//            case PORTRAITS -> PipelineStepType.CHARACTERS;
//            case CHAPTERS -> PipelineStepType.PORTRAITS;
//            case ILLUSTRATIONS -> PipelineStepType.CHAPTERS;
//        };
//    }
//
//    // =========================================================
//    // 5. MOCK GENERATORS
//    // =========================================================
//
//    private String geminiFakeGenerateStyle(String customStyle) throws InterruptedException {
//
//        Thread.sleep(3000);
//
//        if (customStyle != null && !customStyle.isBlank()) {
//            return customStyle;
//        }
//
//        return "Warm, hand-painted watercolor style "
//                + "with soft ink outlines and gentle lighting.";
//    }
//
//    private List<CharacterGenerationResult> geminiFakeGenerateCharacters(String style) throws InterruptedException {
//
//        Thread.sleep(3000);
//
//        return List.of(
//                new CharacterGenerationResult(
//                        "Arthur",
//                        "A tall, broad-shouldered knight "
//                                + "with short dark hair, wearing "
//                                + "weathered silver armor. Style: "
//                                + style
//                ),
//                new CharacterGenerationResult(
//                        "Elara",
//                        "A wise elderly mage with silver hair "
//                                + "tied in a bun, wearing deep blue "
//                                + "robes. Style: "
//                                + style
//                )
//        );
//    }
//
//    private void generatePortraitMock(Project project, Character character) throws InterruptedException {
//        byte[] fakeImageBytes = geminiFakeGeneratePortraitImage(character.getPrompt(), project.getStylePrompt());
//
//        fileStorageService.savePortrait(project.getId(), character.getId(), fakeImageBytes);
//
//        String apiPath = "/api/images/portraits/" + character.getId();
//        character.setPortraitPath(apiPath);
//
//        characterRepository.save(character);
//    }
//
//    private byte[] geminiFakeGeneratePortraitImage(String characterPrompt, String stylePrompt) throws InterruptedException {
//        // Tốn 4 giây sinh 1 ảnh
//        Thread.sleep(4000);
//        // Trả về một mảng byte giả vờ là ảnh (để test logic ghi file)
//        return "fake-png-binary-data".getBytes();
//    }
//}

package dev.phu.gradion.book_illustrator.pipeline.service;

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
            self.failStep(projectId, stepType, e.getMessage());
        }
    }

    // =========================================================
    // 2. STEP PROCESSING
    // =========================================================

    private void processStyle(Long projectId, String customStyle) throws InterruptedException {
        String styleResult = geminiFakeGenerateStyle(customStyle);
        self.completeStyleStep(projectId, styleResult);
    }

    private void processCharacters(Long projectId) throws InterruptedException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<CharacterGenerationResult> results = geminiFakeGenerateCharacters(project.getStylePrompt());
        self.completeCharactersStep(projectId, results);
    }

    private void processPortraits(Long projectId) throws InterruptedException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);

        if (characters.isEmpty()) {
            throw new IllegalStateException("No characters found");
        }

        for (Character character : characters) {
            generatePortraitMock(project, character);
        }

        self.completePortraitsStep(projectId);
    }

    private void processChapters(Long projectId) throws InterruptedException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);

        if (characters.isEmpty()) {
            throw new IllegalStateException("No characters found");
        }

        List<ChapterGenerationResult> results = geminiFakeGenerateChapter(project.getStylePrompt(), characters);

        self.completeChaptersStep(projectId, results);
    }

    private void processIllustrations(Long projectId) throws InterruptedException {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<Character> characters = characterRepository.findAllByProjectIdOrderById(projectId);
        List<Chapter> chapters = chapterRepository.findAllByProjectIdOrderById(projectId);

        if (chapters.isEmpty()) {
            throw new IllegalStateException("No chapters found");
        }
        if (characters.isEmpty()) {
            throw new IllegalStateException("No characters found");
        }

        for (Chapter chapter : chapters) {
            // Thay vì gọi Gemini thật, ta gọi hàm mock
            generateIllustrationMock(project, characters, chapter);
        }

        // Gọi transaction kết thúc toàn bộ dự án
        self.completeFinalStep(projectId, PipelineStepType.ILLUSTRATIONS);
    }

    // =========================================================
    // 3. STATE MANAGEMENT
    // =========================================================

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void startStep(Long userId, Long projectId, PipelineStepType stepType) {
        Project project = projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found or access denied"));

        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));

        validatePreviousStep(projectId, stepType);

        if (step.getStatus() == PipelineStepStatus.RUNNING) {
            throw new IllegalStateException("This step is already running");
        }

        if (step.getStatus() == PipelineStepStatus.SUCCEEDED) {
            throw new IllegalStateException("This step has already completed");
        }

        step.setStatus(PipelineStepStatus.RUNNING);
        step.setStartedAt(Instant.now());
        step.setCompletedAt(null);
        step.setErrorMessage(null);

        pipelineStepRepository.save(step);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeStyleStep(Long projectId, String styleResult) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        project.setStylePrompt(styleResult);
        project.setCurrentStep(PipelineStepType.CHARACTERS);
        project.setStatus(ProjectStatus.IN_PROGRESS);
        projectRepository.save(project);

        markStepSucceeded(projectId, PipelineStepType.STYLE);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeCharactersStep(Long projectId, List<CharacterGenerationResult> results) {
        if (results.size() > 2) {
            throw new IllegalStateException("Gemini returned more than 2 characters");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<Character> characters = results.stream()
                .map(result -> Character.builder()
                        .project(project)
                        .name(result.name())
                        .prompt(result.prompt())
                        .build())
                .toList();

        characterRepository.saveAll(characters);

        project.setCurrentStep(PipelineStepType.PORTRAITS);
        projectRepository.save(project);

        markStepSucceeded(projectId, PipelineStepType.CHARACTERS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completePortraitsStep(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        project.setCurrentStep(PipelineStepType.CHAPTERS);
        projectRepository.save(project);

        markStepSucceeded(projectId, PipelineStepType.PORTRAITS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeChaptersStep(Long projectId, List<ChapterGenerationResult> results) {
        if (results.size() > 1) {
            throw new IllegalStateException("Gemini returned more than 1 chapter");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        List<Chapter> chapters = results.stream()
                .map(result -> Chapter.builder()
                        .project(project)
                        .name(result.name())
                        .prompt(result.prompt())
                        .build())
                .toList();

        chapterRepository.saveAll(chapters);

        project.setCurrentStep(PipelineStepType.ILLUSTRATIONS);
        projectRepository.save(project);

        markStepSucceeded(projectId, PipelineStepType.CHAPTERS);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeFinalStep(Long projectId, PipelineStepType stepType) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));

        // Hoàn tất bước cuối cùng
        step.setStatus(PipelineStepStatus.SUCCEEDED);
        step.setCompletedAt(Instant.now());
        step.setErrorMessage(null);
        pipelineStepRepository.save(step);

        // Đánh dấu Toàn bộ dự án đã DONE
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        project.setStatus(ProjectStatus.DONE);
        project.setCurrentStep(null); // Không còn bước nào tiếp theo
        projectRepository.save(project);
    }


    private void markStepSucceeded(Long projectId, PipelineStepType stepType) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));

        step.setStatus(PipelineStepStatus.SUCCEEDED);
        step.setCompletedAt(Instant.now());
        step.setErrorMessage(null);

        pipelineStepRepository.save(step);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failStep(Long projectId, PipelineStepType stepType, String errorMessage) {
        PipelineStep step = pipelineStepRepository.findByProjectIdAndStepType(projectId, stepType)
                .orElseThrow(() -> new IllegalArgumentException("Pipeline step not found"));

        step.setStatus(PipelineStepStatus.FAILED);
        step.setErrorMessage(errorMessage);
        step.setCompletedAt(Instant.now());

        pipelineStepRepository.save(step);
    }

    // =========================================================
    // 4. VALIDATION
    // =========================================================

    private void validatePreviousStep(Long projectId, PipelineStepType currentStep) {
        if (currentStep == PipelineStepType.STYLE) {
            return;
        }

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

    // =========================================================
    // 5. MOCK GENERATORS
    // =========================================================

    private String geminiFakeGenerateStyle(String customStyle) throws InterruptedException {
        Thread.sleep(3000);
        if (customStyle != null && !customStyle.isBlank()) {
            return customStyle;
        }
        return "Warm, hand-painted watercolor style with soft ink outlines and gentle lighting.";
    }

    private List<CharacterGenerationResult> geminiFakeGenerateCharacters(String style) throws InterruptedException {
        Thread.sleep(3000);
        return List.of(
                new CharacterGenerationResult(
                        "Arthur",
                        "A tall, broad-shouldered knight with short dark hair, wearing weathered silver armor. Style: " + style
                ),
                new CharacterGenerationResult(
                        "Elara",
                        "A wise elderly mage with silver hair tied in a bun, wearing deep blue robes. Style: " + style
                )
        );
    }

    private void generatePortraitMock(Project project, Character character) throws InterruptedException {
        byte[] fakeImageBytes = geminiFakeGeneratePortraitImage(character.getPrompt(), project.getStylePrompt());
        fileStorageService.savePortrait(project.getId(), character.getId(), fakeImageBytes);

        String apiPath = "/api/images/portraits/" + character.getId();
        character.setPortraitPath(apiPath);

        characterRepository.save(character);
    }

    private byte[] geminiFakeGeneratePortraitImage(String characterPrompt, String stylePrompt) throws InterruptedException {
        Thread.sleep(4000);
        return "fake-png-binary-data".getBytes();
    }

    private List<ChapterGenerationResult> geminiFakeGenerateChapter(String style, List<Character> characters) throws InterruptedException {
        Thread.sleep(3000);

        String characterNames = characters.stream()
                .map(Character::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        return List.of(
                new ChapterGenerationResult(
                        "Opening Scene",
                        "A scene featuring " + characterNames + ". Style: " + style + ". The illustration should reflect the opening events of the story."
                )
        );
    }

    private void generateIllustrationMock(Project project, List<Character> characters, Chapter chapter) throws InterruptedException {
        // 1. Mock sinh mảng byte ảnh
        byte[] fakeImageBytes = geminiFakeGenerateIllustration(project.getStylePrompt(), characters, chapter.getPrompt());

        // 2. Lưu file vật lý
        fileStorageService.saveIllustration(project.getId(), chapter.getId(), fakeImageBytes);

        // 3. Đánh api endpoint cho FE đọc
        String apiPath = "/api/images/illustrations/" + chapter.getId();
        chapter.setIllustrationPath(apiPath);

        // Tự động mở một transaction siêu nhỏ để commit đường dẫn ngay lập tức
        chapterRepository.save(chapter);
    }

    private byte[] geminiFakeGenerateIllustration(String style, List<Character> characters, String chapterPrompt) throws InterruptedException {
        // Trả về mảng byte mẫu sau 3 giây
        Thread.sleep(3000);
        return "fake-png-binary-data".getBytes();
    }
}