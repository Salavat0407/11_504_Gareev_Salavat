package ru.itis.models;

import java.time.LocalDateTime;

public class Application {

    private Long id;
    private Long userId;
    private Long internshipId;
    private Long resumeId;
    private String status;
    private LocalDateTime appliedAt;

    public Application(Long id,
                       Long userId,
                       Long internshipId,
                       Long resumeId,
                       String status,
                       LocalDateTime appliedAt) {
        this.id = id;
        this.userId = userId;
        this.internshipId = internshipId;
        this.resumeId = resumeId;
        this.status = status;
        this.appliedAt = appliedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getInternshipId() {
        return internshipId;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }
}
