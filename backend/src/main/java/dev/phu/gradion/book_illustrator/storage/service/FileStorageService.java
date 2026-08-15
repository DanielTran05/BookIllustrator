package dev.phu.gradion.book_illustrator.storage.service;

public interface FileStorageService {
    String saveBook(Long projectId, String content);
    String readBook(String path);
    void deleteProjectFiles(Long projectId);
    String savePortrait(Long projectId, Long characterId, byte[] image);
    String saveIllustration(Long projectId, Long chapterId, byte[] image);
}