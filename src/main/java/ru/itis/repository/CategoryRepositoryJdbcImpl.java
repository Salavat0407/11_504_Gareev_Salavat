package ru.itis.repository;

import ru.itis.models.Category;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryRepositoryJdbcImpl
        implements CategoriesRepository {

    private final DataSource dataSource;

    private static final String SQL_FIND_ALL = """
            SELECT id, name, description
            FROM categories
            ORDER BY name
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, name, description
            FROM categories
            WHERE id = ?
            """;

    public CategoryRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Category> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            List<Category> categories = new ArrayList<>();

            while (resultSet.next()) {
                categories.add(mapCategory(resultSet));
            }

            return categories;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить категории", e
            );
        }
    }

    @Override
    public Optional<Category> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapCategory(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти категорию по id", e
            );
        }
    }

    private Category mapCategory(ResultSet resultSet)
            throws SQLException {

        return new Category(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("description")
        );
    }
}
