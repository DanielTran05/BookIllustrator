package dev.phu.gradion.book_illustrator.pipeline.repository;

import dev.phu.gradion.book_illustrator.pipeline.entity.PipelineStep;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PipelineStepRepository extends JpaRepository<PipelineStep, Long> {

    List<PipelineStep> findAllByProjectIdOrderById(Long projectId);

    Optional<PipelineStep> findByProjectIdAndStepType(Long projectId,PipelineStepType stepType);    //STYLE, CHARACTER, ...

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM PipelineStep p
        WHERE p.project.id = :projectId
          AND p.stepType = :stepType
    """)
    Optional<PipelineStep> findByProjectIdAndStepTypeForUpdate(
            @Param("projectId") Long projectId,
            @Param("stepType") PipelineStepType stepType
    );
}