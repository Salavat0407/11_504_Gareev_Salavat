package ru.itis.repository;

import ru.itis.models.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationsRepository {

    void save(Application application);

    Optional<Application> findById(long id);

    boolean existsByUserIdAndInternshipId(
            long userId, long internshipId);

    List<Application> findByUserId(long userId);

    List<Application> findByInternshipId(long internshipId);

    void updateStatus(long id, String status);
}
