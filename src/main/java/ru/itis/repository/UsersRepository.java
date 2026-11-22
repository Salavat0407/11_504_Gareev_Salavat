package ru.itis.repository;

import ru.itis.models.User;

import java.util.List;
import java.util.Optional;

public interface UsersRepository {

    void save(User user);

    Optional<User> findByEmail(String email);

    List<User> findAll();
}