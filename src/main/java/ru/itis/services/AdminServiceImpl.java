package ru.itis.services;

import ru.itis.models.Internship;
import ru.itis.repository.InternshipsRepository;

import java.util.List;

public class AdminServiceImpl implements AdminService {

    private final InternshipsRepository internshipsRepository;

    public AdminServiceImpl(
            InternshipsRepository internshipsRepository) {
        this.internshipsRepository = internshipsRepository;
    }

    @Override
    public List<Internship> getAllInternships() {
        return internshipsRepository.findAll();
    }

    @Override
    public void updateInternshipStatus(long id, String status) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }

        if (!"OPEN".equals(status) && !"CLOSED".equals(status)) {
            throw new IllegalArgumentException(
                    "Недопустимый статус стажировки"
            );
        }

        if (internshipsRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Стажировка не найдена"
            );
        }

        internshipsRepository.updateStatus(id, status);
    }
}
