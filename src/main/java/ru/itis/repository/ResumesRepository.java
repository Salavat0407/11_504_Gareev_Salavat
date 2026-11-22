package ru.itis.repository;

import ru.itis.models.Resume;

import java.util.List;
import java.util.Optional;

public interface ResumesRepository {

    void save(Resume resume);

    Optional<Resume> findById(long id);

    List<Resume> findByUserId(long userId);
}
