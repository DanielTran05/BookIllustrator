package dev.phu.gradion.book_illustrator.pipeline.repository;

import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PipelineStepRepository
        extends JpaRepository<PipelineStep, Long> {
}