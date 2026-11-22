package ru.itis.models;

import java.time.LocalDateTime;

public class FileInfo {

    private Long id;
    private String originalFileName;
    private String filePath;
    private LocalDateTime uploadedAt;

    public FileInfo(Long id,
                    String originalFileName,
                    String filePath,
                    LocalDateTime uploadedAt) {
        this.id = id;
        this.originalFileName = originalFileName;
        this.filePath = filePath;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
