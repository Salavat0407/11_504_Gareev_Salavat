package ru.itis.repository;

import ru.itis.models.Client;

public interface ClientsRepository {
    Client findOrCreate(String fullName, String phone);
}
