package dev.phu.gradion.book_illustrator.project.repository;

import dev.phu.gradion.book_illustrator.project.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository
        extends JpaRepository<Chapter, Long> {
    List<Chapter> findAllByProjectIdOrderById(Long projectId);
}