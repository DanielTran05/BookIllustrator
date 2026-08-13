package dev.phu.gradion.book_illustrator.user.repository;

import dev.phu.gradion.book_illustrator.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {
}