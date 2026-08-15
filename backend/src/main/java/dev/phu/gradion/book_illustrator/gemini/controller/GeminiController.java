package dev.phu.gradion.book_illustrator.gemini.controller;

import dev.phu.gradion.book_illustrator.gemini.service.GeminiService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/gemini")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GeminiController {
    GeminiService geminiService;

    @GetMapping(produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] testImg() {
        try {
            // 1. Gọi trực tiếp hàm sinh ảnh chân dung từ GeminiService
            byte[] image = geminiService.generatePortrait(
                    "A young Vietnamese boy, short black hair, simple countryside clothes",
                    "Soft watercolor children's book illustration, fresh green colors, warm sunlight"
            );

            // 2. Lưu tạm ra file trên thư mục gốc để kiểm tra thủ công nếu muốn
            Files.write(Path.of("test-image.png"), image);

            // 3. Trả về trực tiếp mảng byte để trình duyệt hiển thị luôn ảnh PNG
            return image;

        } catch (Exception e) {
            throw new RuntimeException("Test image generation failed: " + e.getMessage(), e);
        }
    }
}
