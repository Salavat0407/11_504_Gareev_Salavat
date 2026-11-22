package ru.itis.services;

import ru.itis.dto.CompanyForm;
import ru.itis.models.Company;

import java.util.List;

public interface CompanyService {

    void createCompany(CompanyForm form, Long ownerUserId);
    List<Company> getCompaniesByOwnerId(Long ownerUserId);
}
