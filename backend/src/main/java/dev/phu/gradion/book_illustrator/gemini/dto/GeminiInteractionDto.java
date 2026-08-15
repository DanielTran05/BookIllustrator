package dev.phu.gradion.book_illustrator.gemini.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public final class GeminiInteractionDto {

    private GeminiInteractionDto() {
    }

    // =========================
    // REQUEST
    // =========================

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record InteractionRequest(
            String model,
            Object input,
            @JsonProperty("previous_interaction_id")
            String previousInteractionId,
            @JsonProperty("system_instruction")
            String systemInstruction,
            @JsonProperty("response_format")
            ResponseFormat responseFormat
    ) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ResponseFormat(
            String type,
            @JsonProperty("mime_type")
            String mimeType,
            Map<String, Object> schema,
            @JsonProperty("aspect_ratio")
            String aspectRatio,
            @JsonProperty("image_size")
            String imageSize
    ) {
        public static ResponseFormat json(Map<String, Object> schema) {
            return new ResponseFormat(
                    "text",
                    "application/json",
                    schema,
                    null,
                    null
            );
        }

        public static ResponseFormat image(
                String aspectRatio,
                String imageSize
        ) {
            return new ResponseFormat(
                    "image",
                    null,
                    null,
                    aspectRatio,
                    imageSize
            );
        }
    }

    public record TextInput(
            String type,
            String text
    ) {
        public static TextInput of(String text) {
            return new TextInput("text", text);
        }
    }

    public record DocumentInput(
            String type,
            String uri,

            @JsonProperty("mime_type")
            String mimeType
    ) {
        public static DocumentInput of(
                String uri,
                String mimeType
        ) {
            return new DocumentInput(
                    "document",
                    uri,
                    mimeType
            );
        }
    }

    // =========================
    // RESPONSE
    // =========================

    public record InteractionResponse(
            String id,
            String status,
            List<Step> steps
    ) {
    }

    public record Step(
            String type,
            String status,
            List<OutputContent> content
    ) {
    }

    public record OutputContent(
            String type,
            String text,

            @JsonProperty("data")
            String data,

            @JsonProperty("mime_type")
            String mimeType
    ) {
    }

    // Internal wrapper
    public record InteractionResult(
            String interactionId,
            String text
    ) {
    }
}