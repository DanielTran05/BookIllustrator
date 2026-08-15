package dev.phu.gradion.book_illustrator.project.dto.response;

import dev.phu.gradion.book_illustrator.project.enums.ProjectStatus;

import java.time.Instant;
import java.util.List;

public record ProjectDetailResponse(
        Long id,
        String title,
        ProjectStatus status,
        String bookText,
        Instant createdAt,
        Instant updatedAt,
        String style,
        String interactionId,
        List<CharacterResponse> characters,
        List<ChapterResponse> chapters,
        List<ProjectStepResponse> steps
) {
}

//{
//    "id": 5,
//    "title": "Chuyện ngụ ngôn",
//    "status": "DRAFT",
//    "bookText": "Nội dung người dùng paste HOẶC ruột của file .txt vừa chọn...",
//    "createdAt": "2026-08-13T12:52:51.070372Z",
//    "updatedAt": "2026-08-13T12:52:51.223693Z",
//    "style": null,
//    "characters": [],
//    "chapters": [],
//    "steps": [
//        {
//            "type": "STYLE",
//            "status": "PENDING"
//        },
//        {
//            "type": "CHARACTERS",
//            "status": "PENDING"
//        },
//        {
//            "type": "PORTRAITS",
//            "status": "PENDING"
//        },
//        {
//            "type": "CHAPTERS",
//            "status": "PENDING"
//        },
//        {
//            "type": "ILLUSTRATIONS",
//            "status": "PENDING"
//        }
//    ]
//}