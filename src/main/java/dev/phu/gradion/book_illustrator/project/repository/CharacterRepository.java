package dev.phu.gradion.book_illustrator.project.repository;

import dev.phu.gradion.book_illustrator.project.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CharacterRepository
        extends JpaRepository<Character, Long> {
}