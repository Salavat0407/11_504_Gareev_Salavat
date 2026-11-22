package ru.itis.services;

import ru.itis.models.Internship;

import java.util.List;

public interface AdminService {

    List<Internship> getAllInternships();

    void updateInternshipStatus(long id, String status);
}
