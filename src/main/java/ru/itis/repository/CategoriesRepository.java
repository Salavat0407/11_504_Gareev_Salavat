package ru.itis.repository;

import ru.itis.models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoriesRepository {

    List<Category> findAll();

    Optional<Category> findById(long id);
}
