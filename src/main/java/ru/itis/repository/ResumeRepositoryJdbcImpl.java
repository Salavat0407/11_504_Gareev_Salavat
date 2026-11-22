package ru.itis.repository;

import ru.itis.models.Resume;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResumeRepositoryJdbcImpl implements ResumesRepository {

    private final DataSource dataSource;

    private static final String SQL_INSERT = """
            INSERT INTO resumes (user_id, category_id, file_id, title)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, user_id, category_id, file_id, title
            FROM resumes
            WHERE id = ?
            """;

    private static final String SQL_FIND_BY_USER_ID = """
            SELECT id, user_id, category_id, file_id, title
            FROM resumes
            WHERE user_id = ?
            ORDER BY id DESC
            """;

    public ResumeRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Resume resume) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_INSERT)) {

            statement.setLong(1, resume.getUserId());
            statement.setLong(2, resume.getCategoryId());
            statement.setLong(3, resume.getFileId());
            statement.setString(4, resume.getTitle());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить резюме", e
            );
        }
    }

    @Override
    public Optional<Resume> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResume(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти резюме", e
            );
        }
    }

    @Override
    public List<Resume> findByUserId(long userId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_USER_ID)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<Resume> resumes = new ArrayList<>();

                while (resultSet.next()) {
                    resumes.add(mapResume(resultSet));
                }

                return resumes;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить резюме пользователя", e
            );
        }
    }

    private Resume mapResume(ResultSet resultSet)
            throws SQLException {

        return new Resume(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getLong("category_id"),
                resultSet.getLong("file_id"),
                resultSet.getString("title")
        );
    }
}
