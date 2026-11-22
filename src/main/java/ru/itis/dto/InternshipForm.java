package ru.itis.dto;

public class InternshipForm {

    private String companyId;
    private String categoryId;
    private String title;
    private String description;
    private String deadline;

    public InternshipForm(String companyId,
                          String categoryId,
                          String title,
                          String description,
                          String deadline) {
        this.companyId = companyId;
        this.categoryId = categoryId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
    }

    public String getCompanyId() {
        return companyId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDeadline() {
        return deadline;
    }
}
