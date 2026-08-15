package dev.phu.gradion.book_illustrator.pipeline.entity;

import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepStatus;
import dev.phu.gradion.book_illustrator.pipeline.enums.PipelineStepType;
import dev.phu.gradion.book_illustrator.project.entity.Project;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(
    name = "pipeline_steps",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_pipeline_step_project_type",
            columnNames = {"project_id", "step_type"}
        )
    }
)
public class PipelineStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "step_type", nullable = false)
    PipelineStepType stepType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    PipelineStepStatus status;

    Instant startedAt;

    Instant completedAt;

    @Column(columnDefinition = "TEXT")
    String errorMessage;

    @Version
    @Column(columnDefinition = "bigint default 0")
    private Long version;
}