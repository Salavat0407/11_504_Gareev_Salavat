package ru.itis.services;

import ru.itis.dto.CompanyForm;
import ru.itis.models.Company;
import ru.itis.repository.CompaniesRepository;

import java.net.URI;
import java.util.List;

public class CompanyServiceImpl implements CompanyService {

    private final CompaniesRepository companiesRepository;

    public CompanyServiceImpl(CompaniesRepository companiesRepository) {
        this.companiesRepository = companiesRepository;
    }

    @Override
    public void createCompany(CompanyForm form, Long ownerUserId) {
        if (ownerUserId == null || ownerUserId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить владельца компании"
            );
        }

        if (form == null || form.getName() == null || form.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Введите название компании"
            );
        }

        String name = form.getName().trim();

        if (name.length() > 150) {
            throw new IllegalArgumentException(
                    "Название компании должно содержать не более 150 символов"
            );
        }

        String description = form.getDescription();
        String website = form.getWebsite();

        if (website != null) {
            website = website.trim();

            if (website.isEmpty()) {
                website = null;
            }
        }

        if (website != null) {
            if (website.length() > 255) {
                throw new IllegalArgumentException(
                        "Адрес сайта должен содержать не более 255 символов"
                );
            }

            if (!isValidWebsite(website)) {
                throw new IllegalArgumentException(
                        "Укажите адрес сайта с http:// или https://"
                );
            }
        }

        Company company = new Company(
                null,
                ownerUserId,
                name,
                description,
                website
        );

        companiesRepository.save(company);
    }

    @Override
    public List<Company> getCompaniesByOwnerId(Long ownerUserId) {
        if (ownerUserId == null || ownerUserId <= 0) {
            throw new IllegalArgumentException(
                    "Не удалось определить владельца компаний"
            );
        }

        return companiesRepository.findByOwnerId(ownerUserId);
    }

    private boolean isValidWebsite(String website) {
        try {
            URI uri = URI.create(website);

            String scheme = uri.getScheme();

            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getHost() != null; //example.com

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
