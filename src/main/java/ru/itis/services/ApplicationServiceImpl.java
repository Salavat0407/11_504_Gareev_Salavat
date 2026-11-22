package ru.itis.services;

import ru.itis.models.Application;
import ru.itis.models.Internship;
import ru.itis.models.Resume;
import ru.itis.repository.ApplicationsRepository;
import ru.itis.repository.InternshipsRepository;
import ru.itis.repository.ResumesRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationsRepository applicationsRepository;
    private final InternshipsRepository internshipsRepository;
    private final ResumesRepository resumesRepository;

    public ApplicationServiceImpl(
            ApplicationsRepository applicationsRepository,
            InternshipsRepository internshipsRepository,
            ResumesRepository resumesRepository) {

        this.applicationsRepository = applicationsRepository;
        this.internshipsRepository = internshipsRepository;
        this.resumesRepository = resumesRepository;
    }

    @Override
    public void submitApplication(long internshipId, long resumeId, Long userId) {
        checkUserId(userId);

        if (internshipId <= 0 || resumeId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректная стажировка или резюме"
            );
        }

        Internship internship = internshipsRepository
                .findById(internshipId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Стажировка не найдена"
                ));

        if (!"OPEN".equals(internship.getStatus())) {
            throw new IllegalArgumentException(
                    "Приём откликов на эту стажировку закрыт"
            );
        }

        if (internship.getDeadline() != null && internship.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Срок подачи откликов истёк"
            );
        }

        Resume resume = resumesRepository.findById(resumeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Резюме не найдено"
                ));

        if (!userId.equals(resume.getUserId())) {
            throw new IllegalArgumentException(
                    "Можно отправлять только своё резюме"
            );
        }

        if (applicationsRepository.existsByUserIdAndInternshipId(userId, internshipId)) {
            throw new IllegalArgumentException(
                    "Вы уже откликнулись на эту стажировку"
            );
        }

        Application application = new Application(
                null,
                userId,
                internshipId,
                resumeId,
                "NEW",
                LocalDateTime.now()
        );

        applicationsRepository.save(application);
    }

    @Override
    public List<Application> getApplicationsByUserId(Long userId) {
        checkUserId(userId);

        return applicationsRepository.findByUserId(userId);
    }

    @Override
    public List<Application> getApplicationsForEmployer(long internshipId, Long employerId) {
        checkInternshipOwner(internshipId, employerId);

        return applicationsRepository.findByInternshipId(internshipId);
    }

    @Override
    public Application getApplicationForEmployer(long applicationId, Long employerId) {
        checkUserId(employerId);

        if (applicationId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID отклика"
            );
        }

        Application application = applicationsRepository
                .findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Отклик не найден"
                ));

        checkInternshipOwner(application.getInternshipId(), employerId);

        return application;
    }

    @Override
    public void updateStatus(long applicationId, String status, Long employerId) {
        Application application = getApplicationForEmployer(
                applicationId, employerId
        );

        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException(
                    "Недопустимый статус отклика"
            );
        }

        applicationsRepository.updateStatus(application.getId(), status);
    }

    private void checkUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить пользователя"
            );
        }
    }

    private void checkInternshipOwner(long internshipId, Long employerId) {

        checkUserId(employerId);

        if (internshipId <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }

        Internship internship = internshipsRepository
                .findById(internshipId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Стажировка не найдена"
                ));

        if (!employerId.equals(internship.getAuthorId())) {
            throw new IllegalArgumentException(
                    "Нет доступа к откликам на чужую стажировку"
            );
        }
    }
}
