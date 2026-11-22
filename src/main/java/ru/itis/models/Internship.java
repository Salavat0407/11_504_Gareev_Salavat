package ru.itis.models;

import java.time.LocalDate;

public class Internship {

    private Long id;
    private Long companyId;
    private Long authorId;
    private Long categoryId;
    private String title;
    private String description;
    private LocalDate deadline;
    private String status; //OPEN OR CLOSED

    public Internship(Long id,
                      Long companyId,
                      Long authorId,
                      Long categoryId,
                      String title,
                      String description,
                      LocalDate deadline,
                      String status) {
        this.id = id;
        this.companyId = companyId;
        this.authorId = authorId;
        this.categoryId = categoryId;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public String getStatus() {
        return status;
    }
}
