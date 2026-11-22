package ru.itis.dto;

public class ResumeForm {

    private String title;
    private String categoryId;

    public ResumeForm(String title, String categoryId) {
        this.title = title;
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getCategoryId() {
        return categoryId;
    }
}
