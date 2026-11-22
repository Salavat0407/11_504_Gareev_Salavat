package ru.itis.services;

import ru.itis.models.Application;

import java.util.List;

public interface ApplicationService {

    void submitApplication(long internshipId, long resumeId, Long userId);

    List<Application> getApplicationsByUserId(Long userId);

    List<Application> getApplicationsForEmployer(
            long internshipId, Long employerId);

    Application getApplicationForEmployer(
            long applicationId, Long employerId);

    void updateStatus(long applicationId,
                      String status,
                      Long employerId);
}
