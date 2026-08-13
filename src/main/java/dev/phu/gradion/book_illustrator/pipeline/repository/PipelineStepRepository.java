package dev.phu.gradion.book_illustrator.pipeline.repository;

import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PipelineStepRepository extends JpaRepository<PipelineStep, Long> {

    List<PipelineStep> findAllByProjectIdOrderById(Long projectId);

    Optional<PipelineStep> findByProjectIdAndStepType(
            Long projectId,
            PipelineStepType stepType                           //STYLE, CHARACTER, ...
    );
}