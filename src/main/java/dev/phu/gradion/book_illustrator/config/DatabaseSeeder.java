package dev.phu.gradion.book_illustrator.config;

import dev.phu.gradion.book_illustrator.user.entity.User;
import dev.phu.gradion.book_illustrator.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                User defaultUser = User.builder()
                        .name("user")
                        .email("user@gmail.com")
                        .build();
                userRepository.save(defaultUser);
                System.out.println("Đã tạo Default User thành công!");
            }
        };
    }
}