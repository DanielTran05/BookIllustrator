package dev.phu.gradion.book_illustrator.storage.service;

public interface FileStorageService {
    String saveBook(Long projectId, String content);
    String readBook(String path);
    void deleteProjectFiles(Long projectId);
}