package ru.itis.services;

import ru.itis.dto.InternshipForm;
import ru.itis.models.Company;
import ru.itis.models.Internship;
import ru.itis.repository.CategoriesRepository;
import ru.itis.repository.CompaniesRepository;
import ru.itis.repository.InternshipsRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class InternshipServiceImpl implements InternshipService {

    private final InternshipsRepository internshipsRepository;
    private final CompaniesRepository companiesRepository;
    private final CategoriesRepository categoriesRepository;

    public InternshipServiceImpl(
            InternshipsRepository internshipsRepository,
            CompaniesRepository companiesRepository,
            CategoriesRepository categoriesRepository) {

        this.internshipsRepository = internshipsRepository;
        this.companiesRepository = companiesRepository;
        this.categoriesRepository = categoriesRepository;
    }

    /*
    общая проверка и подготовка
     */
    private Internship prepareInternship(InternshipForm form, Long authorId){

        if (authorId == null || authorId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить автора стажировки"
            );
        }

        if (form == null) {
            throw new IllegalArgumentException(
                    "Данные формы отсутствуют"
            );
        }

        if (form.getTitle() == null || form.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Введите название стажировки"
            );
        }

        String title = form.getTitle().trim();

        if (title.length() > 200) {
            throw new IllegalArgumentException(
                    "Название должно содержать не более 200 символов"
            );
        }

        if (form.getDescription() == null || form.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Введите описание стажировки"
            );
        }

        String description = form.getDescription().trim();

        long companyId = parseId(form.getCompanyId(), "Выберите корректную компанию");

        long categoryId = parseId(form.getCategoryId(), "Выберите корректную категорию");

        Company company = companiesRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Компания не найдена"
                ));

        if (!authorId.equals(company.getOwnerUserId())) {
            throw new IllegalArgumentException(
                    "Можно публиковать стажировки только от своей компании"
            );
        }

        if (categoriesRepository.findById(categoryId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Категория не найдена"
            );
        }

        LocalDate deadline = parseDeadline(form.getDeadline());

        Internship internship = new Internship(
                null,
                companyId,
                authorId,
                categoryId,
                title,
                description,
                deadline,
                "OPEN"
        );

        return internship;
    }


    /*
    создание
     */
    @Override
    public void createInternship(InternshipForm form, Long authorId) {
        Internship internship = prepareInternship(form, authorId);

        internshipsRepository.save(internship);
    }


    /*
    получение с проверкой автора
     */
    @Override
    public Internship getInternshipForEditing(long id, Long authorId) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }

        if (authorId == null || authorId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить пользователя"
            );
        }

        Internship internship = internshipsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Стажировка не найдена"
                ));

        if (!authorId.equals(internship.getAuthorId())) {
            throw new IllegalArgumentException(
                    "Можно изменять только свои стажировки"
            );
        }

        return internship;
    }


    /*
    изменение
     */
    @Override
    public void updateInternship(long id, InternshipForm form, Long authorId) {

        Internship existing = getInternshipForEditing(id, authorId);

        Internship prepared = prepareInternship(form, authorId);

        Internship updated = new Internship(
                existing.getId(),
                prepared.getCompanyId(),
                existing.getAuthorId(),
                prepared.getCategoryId(),
                prepared.getTitle(),
                prepared.getDescription(),
                prepared.getDeadline(),
                existing.getStatus()
        );

        internshipsRepository.update(updated);
    }

    /*
    список автора
     */
    @Override
    public List<Internship> getInternshipsByAuthorId(Long authorId) {
        if (authorId == null || authorId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить автора стажировок"
            );
        }

        return internshipsRepository.findByAuthorId(authorId);
    }

    @Override
    public void deleteInternship(long id, Long authorId) {
        getInternshipForEditing(id, authorId); //проверка существования стажировки и автора

        internshipsRepository.deleteById(id);
    }

    @Override
    public List<Internship> getAllInternships() {
        return internshipsRepository.findAll();
    }

    @Override
    public Internship getInternshipById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }

        return internshipsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Стажировка не найдена"
                ));
    }

    /*
    преобразование ID
     */
    private long parseId(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }

        long id;

        try {
            id = Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }

        if (id <= 0) {
            throw new IllegalArgumentException(errorMessage);
        }

        return id;
    }

    /*
    преобразование даты
     */
    private LocalDate parseDeadline(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Укажите корректную дату окончания приёма откликов"
            );
        }
    }
}
