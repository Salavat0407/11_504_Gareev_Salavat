package ru.itis.services;

import ru.itis.dto.ResumeForm;
import ru.itis.models.Resume;
import ru.itis.repository.CategoriesRepository;
import ru.itis.repository.ResumesRepository;

import java.io.InputStream;
import java.util.List;

public class ResumeServiceImpl implements ResumeService {

    private final ResumesRepository resumesRepository;
    private final CategoriesRepository categoriesRepository;
    private final FilesService filesService;

    public ResumeServiceImpl(
            ResumesRepository resumesRepository,
            CategoriesRepository categoriesRepository,
            FilesService filesService) {

        this.resumesRepository = resumesRepository;
        this.categoriesRepository = categoriesRepository;
        this.filesService = filesService;
    }

    @Override
    public void createResume(ResumeForm form,
                             Long userId,
                             InputStream inputStream,
                             String originalFileName,
                             String contentType,
                             long size) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить владельца резюме"
            );
        }

        if (form == null
                || form.getTitle() == null
                || form.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Введите название резюме"
            );
        }

        String title = form.getTitle().trim();

        if (title.length() > 150) {
            throw new IllegalArgumentException(
                    "Название резюме должно содержать не более 150 символов"
            );
        }

        long categoryId = parseCategoryId(form.getCategoryId());

        if (categoriesRepository.findById(categoryId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Категория не найдена"
            );
        }

        Long fileId = filesService.saveFileToStorage(
                inputStream,
                originalFileName,
                contentType,
                size
        );

        Resume resume = new Resume(
                null,
                userId,
                categoryId,
                fileId,
                title
        );

        resumesRepository.save(resume);
    }

    @Override
    public List<Resume> getResumesByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить пользователя"
            );
        }

        return resumesRepository.findByUserId(userId);
    }

    @Override
    public Resume getResumeForOwner(long id, Long userId) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID резюме"
            );
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить пользователя"
            );
        }

        Resume resume = resumesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Резюме не найдено"
                ));

        if (!userId.equals(resume.getUserId())) {
            throw new IllegalArgumentException(
                    "Доступ к чужому резюме запрещён"
            );
        }

        return resume;
    }

    private long parseCategoryId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Выберите категорию"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректная категория"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректная категория"
            );
        }
    }
}
