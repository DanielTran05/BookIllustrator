package dev.phu.gradion.book_illustrator.user.repository;

import dev.phu.gradion.book_illustrator.user.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {
}