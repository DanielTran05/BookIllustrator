package dev.phu.gradion.book_illustrator.project.dto.response;

import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;

public record ProjectStepResponse(
        PipelineStepType type,
        PipelineStepStatus status,
        String errorMessage
) {
}