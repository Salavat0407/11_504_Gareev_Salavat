package ru.itis.services;

import ru.itis.dto.InternshipForm;
import ru.itis.models.Internship;

import java.util.List;

public interface InternshipService {

    void createInternship(InternshipForm form, Long authorId);
    List<Internship> getInternshipsByAuthorId(Long authorId);
    Internship getInternshipForEditing(long id, Long authorId);
    void updateInternship(long id, InternshipForm form, Long authorId);
    void deleteInternship(long id, Long authorId);
    List<Internship> getAllInternships();
    Internship getInternshipById(long id);
}
