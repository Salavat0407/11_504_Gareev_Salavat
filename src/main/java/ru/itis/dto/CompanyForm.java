package ru.itis.dto;

public class CompanyForm {

    private String name;
    private String description;
    private String website;

    public CompanyForm(String name,
                       String description,
                       String website) {
        this.name = name;
        this.description = description;
        this.website = website;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getWebsite() {
        return website;
    }
}
