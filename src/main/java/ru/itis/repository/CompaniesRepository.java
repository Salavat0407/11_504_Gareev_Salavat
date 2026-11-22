package ru.itis.repository;

import ru.itis.models.Company;

import java.util.List;
import java.util.Optional;

public interface CompaniesRepository {

    void save(Company company);

    Optional<Company> findById(long id);

    List<Company> findByOwnerId(long ownerUserId);
}
