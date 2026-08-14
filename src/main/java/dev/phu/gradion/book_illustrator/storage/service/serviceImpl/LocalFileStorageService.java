package dev.phu.gradion.book_illustrator.storage.service.serviceImpl;

import dev.phu.gradion.book_illustrator.storage.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path rootPath;

    public LocalFileStorageService(@Value("${app.storage.root:./data}") String rootPath) {
        this.rootPath = Path.of(rootPath);
    }

    @Override
    public String saveBook(Long projectId, String content) {
        try {
            //→ D:/data/projects/{projectId}
            Path projectDir = rootPath
                    .resolve("projects")
                    .resolve(String.valueOf(projectId));

            //create File on disk if not exist
            Files.createDirectories(projectDir);

            //→ D:/data/projects/{projectId}/book.txt => create and write content to this file
            Path bookPath = projectDir.resolve("book.txt");
            Files.writeString(bookPath, content);

            //return file path
            return rootPath
                    .resolve("projects")
                    .resolve(String.valueOf(projectId))
                    .resolve("book.txt")
                    .toString();

        } catch (IOException e) {
            throw new IllegalStateException("Failed to save book", e);
        }
    }

    @Override
    public String readBook(String path) {
        try {
            return Files.readString(
                    Path.of(path),
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read book: " + path, e
            );
        }
    }

    @Override
    public String savePortrait(Long projectId, Long characterId, byte[] image) {
        try {
            Path directory = rootPath
                    .resolve("projects")
                    .resolve(String.valueOf(projectId))
                    .resolve("portraits");

            Files.createDirectories(directory);

            Path imagePath = directory.resolve(characterId + ".png");

            Files.write(imagePath, image);

            return imagePath.toString();

        } catch (IOException e) {
            throw new IllegalStateException("Failed to save portrait", e
            );
        }
    }

    public String saveIllustration(Long projectId, Long chapterId, byte[] image) {
        try {
            Path directory = rootPath
                    .resolve("projects")
                    .resolve(String.valueOf(projectId))
                    .resolve("illustrations");

            Files.createDirectories(directory);

            Path imagePath = directory.resolve(chapterId + ".png");
            Files.write(imagePath, image);

            return imagePath.toString().replace("\\", "/");

        } catch (IOException e) {
            throw new IllegalStateException("Failed to save illustration", e);
        }
    }

    @Override
    public void deleteProjectFiles(Long projectId) {
        // implement later
    }
}