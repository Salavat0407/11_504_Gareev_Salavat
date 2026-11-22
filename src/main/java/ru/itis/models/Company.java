package ru.itis.models;

public class Company {

    private Long id;
    private Long ownerUserId;
    private String name;
    private String description;
    private String website;

    public Company(Long id, Long ownerUserId, String name, String description, String website) {
        this.id = id;
        this.ownerUserId = ownerUserId;
        this.name = name;
        this.description = description;
        this.website = website;
    }

    public Long getId() {
        return id;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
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
