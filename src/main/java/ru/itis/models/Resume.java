package ru.itis.models;

public class Resume {

    private Long id;
    private Long userId;
    private Long categoryId;
    private Long fileId;
    private String title;

    public Resume(Long id,
                  Long userId,
                  Long categoryId,
                  Long fileId,
                  String title) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.fileId = fileId;
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Long getFileId() {
        return fileId;
    }

    public String getTitle() {
        return title;
    }
}
