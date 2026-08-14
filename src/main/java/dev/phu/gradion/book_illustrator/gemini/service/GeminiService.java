package dev.phu.gradion.book_illustrator.gemini.service;

// IMPORT CHUẨN CỦA JACKSON
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.phu.gradion.book_illustrator.gemini.dto.GeminiInteractionDto;
import dev.phu.gradion.book_illustrator.project.dto.response.ChapterGenerationResult;
import dev.phu.gradion.book_illustrator.project.dto.response.CharacterGenerationResult;
import dev.phu.gradion.book_illustrator.project.entity.Character;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GeminiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String textModel;
    private final String imageModel;
    private final String apiKey;
    private final boolean mockImageGeneration;

    public GeminiService(
            @Value("${gemini.api-url}") String apiUrl,
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.text-model}") String textModel,
            @Value("${gemini.image-model}") String imageModel,
            @Value("${gemini.mock-image-generation:false}") boolean mockImageGeneration,
            ObjectMapper objectMapper
    ) {
        this.apiKey = apiKey;
        this.textModel = textModel;
        this.imageModel = imageModel;
        this.mockImageGeneration = mockImageGeneration;
        this.objectMapper = objectMapper;

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("x-goog-api-key", apiKey)
                .build();
    }

    // =========================================================
    // FILE UPLOAD & TEXT GENERATION (GIỮ NGUYÊN NHƯ CŨ)
    // =========================================================

    public String readBook(String bookTextPath) {
        try {
            return Files.readString(Path.of(bookTextPath));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read book file", e);
        }
    }

    public GeminiInteractionDto.InteractionResult generateStyle(
            String bookText, // Đổi tên tham số cho rõ nghĩa
            String customStyle
    ) {

        String prompt = (customStyle != null && !customStyle.isBlank())
                ? """
                  The user specified this visual style:
                  %s

                  Use this style as the visual direction.
                  Refine and apply it consistently when creating
                  prompts for the later illustration pipeline.
                  """
                .formatted(customStyle)
                : """
                  Analyze the book and choose a suitable visual
                  illustration style.

                  Describe the style in enough detail that later
                  character portraits and scene illustrations can
                  reuse it consistently.
                  """;

        List<Object> input = List.of(
                GeminiInteractionDto.TextInput.of(prompt),
                GeminiInteractionDto.TextInput.of(bookText)
        );

        return createInteraction(
                input,
                null,
                null
        );
    }

    public GeminiInteractionDto.InteractionResult generateCharacters(String previousInteractionId) {
        String prompt = "Using the book context and visual style from the previous interaction: Identify the main adult characters only. Return at most 2 characters. For each character provide name and detailed visual image prompt. The prompts must preserve the established visual style.";

        Map<String, Object> schema = Map.of(
                "type", "array",
                "items", Map.of("type", "object", "properties", Map.of("name", Map.of("type", "string"), "prompt", Map.of("type", "string")), "required", List.of("name", "prompt"))
        );

        return createInteraction(List.of(GeminiInteractionDto.TextInput.of(prompt)), previousInteractionId, GeminiInteractionDto.ResponseFormat.json(schema));
    }

    public GeminiInteractionDto.InteractionResult generateChapter(
            String previousInteractionId
    ) {
        String prompt = """
                Generate exactly ONE chapter for the illustration pipeline.

                Return ONLY valid JSON.
                Do not return Markdown.
                Do not return explanations.
                Do not return a visual style guide.
                Do not return multiple scenes.
                Do not return headings.
                Do not include analysis.

                The JSON must contain exactly these fields:
                - name: short chapter/scene title
                - prompt: ONE concise English image-generation prompt

                The prompt must:
                - describe ONE specific scene from the book
                - include the relevant characters
                - incorporate the established visual style
                - describe the environment, lighting, mood and composition
                - be suitable to send directly to an image-generation model
                - NOT contain instructions for another AI
                - NOT contain sections such as "Visual Style Guide", "Color Palette", "Style Consistency", or "Pipeline"
                - NOT contain Markdown or quotation marks around the prompt

                Maximum prompt length: 150 words.

                Return exactly one item in the array.
                """;

        Map<String, Object> schema = Map.of(
                "type", "array",
                "minItems", 1,
                "maxItems", 1,
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "name", Map.of("type", "string"),
                                "prompt", Map.of("type", "string")
                        ),
                        "required", List.of("name", "prompt"),
                        "propertyOrdering", List.of("name", "prompt")
                )
        );

        return createInteraction(
                List.of(GeminiInteractionDto.TextInput.of(prompt)),
                previousInteractionId,
                GeminiInteractionDto.ResponseFormat.json(schema)
        );
    }

    // =========================================================
    // IMAGE GENERATION
    // =========================================================

    public byte[] generatePortrait(String characterPrompt, String stylePrompt) {
        String prompt = "Create one portrait illustration. Character: " + characterPrompt + ". Overall visual style: " + stylePrompt + ". No text. Single illustration. Portrait composition.";
        return createImage(prompt);
    }

    public byte[] generateIllustration(String style, List<Character> characters, String chapterPrompt) {
        StringBuilder prompt = new StringBuilder("Create one scene illustration. Scene: " + chapterPrompt + ". Overall visual style: " + style + ". Keep all characters visually consistent with their established visual appearance. Characters: ");
        for (Character character : characters) {
            prompt.append("\n- ").append(character.getName()).append(": ").append(character.getPrompt());
        }
        return createImage(prompt.toString());
    }

    // =========================================================
    // PARSING (FIXED TYPEREFERENCE DIAMOND OPERATOR)
    // =========================================================

    public List<CharacterGenerationResult> parseCharacters(String json) {
        try {
            // FIX: Khai báo rõ kiểu List<CharacterGenerationResult> bên trong ngoặc nhọn
            return objectMapper.readValue(json, new TypeReference<List<CharacterGenerationResult>>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse characters from Gemini", e);
        }
    }

    public List<ChapterGenerationResult> parseChapters(String json) {
        try {
            // FIX: Khai báo rõ kiểu List<ChapterGenerationResult> bên trong ngoặc nhọn
            return objectMapper.readValue(json, new TypeReference<List<ChapterGenerationResult>>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse chapter from Gemini", e);
        }
    }

    // =========================================================
    // INTERACTIONS API
    // =========================================================

    private GeminiInteractionDto.InteractionResult createInteraction(List<Object> input, String previousInteractionId, GeminiInteractionDto.ResponseFormat responseFormat) {
        GeminiInteractionDto.InteractionRequest request = new GeminiInteractionDto.InteractionRequest(textModel, input, previousInteractionId, null, responseFormat);
        GeminiInteractionDto.InteractionResponse response = restClient.post()
                .uri("/interactions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GeminiInteractionDto.InteractionResponse.class);

        if (response == null || response.id() == null || !"completed".equalsIgnoreCase(response.status())) {
            throw new IllegalStateException("Gemini interaction did not complete successfully");
        }
        return new GeminiInteractionDto.InteractionResult(response.id(), extractText(response));
    }

    private String extractText(GeminiInteractionDto.InteractionResponse response) {
        if (response.steps() == null) throw new IllegalStateException("Gemini returned no steps");
        for (GeminiInteractionDto.Step step : response.steps()) {
            if (!"model_output".equals(step.type()) || step.content() == null) continue;
            for (GeminiInteractionDto.OutputContent content : step.content()) {
                if ("text".equals(content.type()) && content.text() != null) return content.text();
            }
        }
        throw new IllegalStateException("No text output returned by Gemini");
    }

//    private byte[] createImage(String prompt) {
//        Map<String, Object> requestBody = Map.of(
//                "contents", List.of(
//                        Map.of(
//                                "parts", List.of(
//                                        Map.of("text", prompt)
//                                )
//                        )
//                ),
//                "generationConfig", Map.of(
//                        "responseModalities", List.of("IMAGE")
//                )
//        );
//
//        try {
//            Map<String, Object> response = restClient.post()
//                    .uri("/models/" + imageModel + ":generateContent")
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .body(requestBody)
//                    .retrieve()
//                    .body(Map.class);
//
//            if (response == null) {
//                throw new IllegalStateException(
//                        "Gemini image generation returned empty response"
//                );
//            }
//
//            List<Map<String, Object>> candidates =
//                    (List<Map<String, Object>>) response.get("candidates");
//
//            if (candidates == null || candidates.isEmpty()) {
//                throw new IllegalStateException(
//                        "Gemini image generation returned no candidates"
//                );
//            }
//
//            Map<String, Object> content =
//                    (Map<String, Object>) candidates.get(0).get("content");
//
//            if (content == null) {
//                throw new IllegalStateException(
//                        "Gemini response does not contain content"
//                );
//            }
//
//            List<Map<String, Object>> parts =
//                    (List<Map<String, Object>>) content.get("parts");
//
//            if (parts == null || parts.isEmpty()) {
//                throw new IllegalStateException(
//                        "Gemini response does not contain parts"
//                );
//            }
//
//            for (Map<String, Object> part : parts) {
//
//                Map<String, Object> inlineData =
//                        (Map<String, Object>) part.get("inlineData");
//
//                if (inlineData == null) {
//                    continue;
//                }
//
//                String base64Data =
//                        (String) inlineData.get("data");
//
//                if (base64Data == null || base64Data.isBlank()) {
//                    continue;
//                }
//
//                return Base64.getDecoder().decode(base64Data);
//            }
//
//            throw new IllegalStateException(
//                    "Gemini response does not contain generated image data"
//            );
//
//        } catch (Exception e) {
//            log.error("Gemini image generation failed", e);
//
//            throw new IllegalStateException(
//                    "Failed to generate image from Gemini",
//                    e
//            );
//        }
//    }
    private byte[] createImage(String prompt) {

        if (mockImageGeneration) {
            log.info("Mock image generation is enabled.");
            return loadMockImageBytes();
        }

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "responseModalities", List.of("IMAGE")
                )
        );

        try {
            Map<String, Object> response = restClient.post()
                    .uri("/models/" + imageModel + ":generateContent")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Gemini image generation returned empty response"
                );
            }

            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) response.get("candidates");

            if (candidates == null || candidates.isEmpty()) {
                throw new IllegalStateException(
                        "Gemini image generation returned no candidates"
                );
            }

            Map<String, Object> content =
                    (Map<String, Object>) candidates.get(0).get("content");

            if (content == null) {
                throw new IllegalStateException(
                        "Gemini response does not contain content"
                );
            }

            List<Map<String, Object>> parts =
                    (List<Map<String, Object>>) content.get("parts");

            if (parts == null || parts.isEmpty()) {
                throw new IllegalStateException(
                        "Gemini response does not contain parts"
                );
            }

            for (Map<String, Object> part : parts) {

                Map<String, Object> inlineData =
                        (Map<String, Object>) part.get("inlineData");

                if (inlineData == null) {
                    continue;
                }

                String base64Data =
                        (String) inlineData.get("data");

                if (base64Data != null && !base64Data.isBlank()) {
                    return Base64.getDecoder().decode(base64Data);
                }
            }

            throw new IllegalStateException(
                    "Gemini response does not contain generated image data"
            );

        } catch (Exception e) {
            log.error("Gemini image generation failed", e);
            throw new IllegalStateException(
                    "Failed to generate image from Gemini",
                    e
            );
        }
    }

    // Hàm phụ trợ đọc file ảnh mẫu từ thư mục resources/mock/illustration.png
    private byte[] loadMockImageBytes() {
        try (var inputStream =
                     getClass().getResourceAsStream("/mock/illustration.png")) {

            if (inputStream == null) {
                throw new IllegalStateException(
                        "Mock image not found: /mock/illustration.png"
                );
            }

            return inputStream.readAllBytes();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load mock image",
                    e
            );
        }
    }

}