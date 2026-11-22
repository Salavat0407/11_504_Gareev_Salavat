package ru.itis.repository;

import ru.itis.models.Internship;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class InternshipRepositoryJdbcImpl
        implements InternshipsRepository {

    private final DataSource dataSource;

    private static final String SQL_INSERT = """
            INSERT INTO internships
                (company_id, author_id, category_id,
                 title, description, deadline, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, company_id, author_id, category_id,
                   title, description, deadline, status
            FROM internships
            WHERE id = ?
            """;
    private static final String SQL_FIND_ALL = """
        SELECT id, company_id, author_id, category_id,
               title, description, deadline, status
        FROM internships
        ORDER BY id DESC
        """;

    private static final String SQL_FIND_BY_AUTHOR_ID = """
        SELECT id, company_id, author_id, category_id,
               title, description, deadline, status
        FROM internships
        WHERE author_id = ?
        ORDER BY id DESC
        """;
    private static final String SQL_UPDATE = """
        UPDATE internships
        SET company_id = ?,
            category_id = ?,
            title = ?,
            description = ?,
            deadline = ?,
            status = ?
        WHERE id = ?
        """;

    private static final String SQL_DELETE_BY_ID = """
        DELETE FROM internships
        WHERE id = ?
        """;

    private static final String SQL_UPDATE_STATUS = """
        UPDATE internships
        SET status = ?
        WHERE id = ?
        """;

    public InternshipRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Internship internship) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_INSERT)) {

            statement.setLong(1, internship.getCompanyId());
            statement.setLong(2, internship.getAuthorId());
            statement.setLong(3, internship.getCategoryId());
            statement.setString(4, internship.getTitle());
            statement.setString(5, internship.getDescription());

            if (internship.getDeadline() == null) {
                statement.setNull(6, java.sql.Types.DATE);
            } else {
                statement.setDate(
                        6,
                        Date.valueOf(internship.getDeadline())
                );
            }

            statement.setString(7, internship.getStatus());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить стажировку", e
            );
        }
    }

    @Override
    public Optional<Internship> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapInternship(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти стажировку по id", e
            );
        }
    }

    private Internship mapInternship(ResultSet resultSet)
            throws SQLException {

        Date deadline = resultSet.getDate("deadline");

        return new Internship(
                resultSet.getLong("id"),
                resultSet.getLong("company_id"),
                resultSet.getLong("author_id"),
                resultSet.getLong("category_id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                deadline == null ? null : deadline.toLocalDate(),
                resultSet.getString("status")
        );
    }

    @Override
    public List<Internship> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            List<Internship> internships = new ArrayList<>();

            while (resultSet.next()) {
                internships.add(mapInternship(resultSet));
            }

            return internships;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить список стажировок", e
            );
        }
    }

    @Override
    public List<Internship> findByAuthorId(long authorId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_AUTHOR_ID)) {

            statement.setLong(1, authorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<Internship> internships = new ArrayList<>();

                while (resultSet.next()) {
                    internships.add(mapInternship(resultSet));
                }

                return internships;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить стажировки автора", e
            );
        }
    }

    @Override
    public void update(Internship internship) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_UPDATE)) {

            statement.setLong(1, internship.getCompanyId());
            statement.setLong(2, internship.getCategoryId());
            statement.setString(3, internship.getTitle());
            statement.setString(4, internship.getDescription());

            if (internship.getDeadline() == null) {
                statement.setNull(5, java.sql.Types.DATE);
            } else {
                statement.setDate(
                        5,
                        Date.valueOf(internship.getDeadline())
                );
            }

            statement.setString(6, internship.getStatus());
            statement.setLong(7, internship.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось изменить стажировку", e
            );
        }
    }

    @Override
    public void deleteById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_DELETE_BY_ID)) {

            statement.setLong(1, id);

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Нельзя удалить стажировку: на неё уже есть отклики. "
                                + "Можно закрыть приём откликов через администратора.",
                        e
                );
            }

            throw new IllegalStateException(
                    "Не удалось удалить стажировку", e
            );
        }
    }

    @Override
    public void updateStatus(long id, String status) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_UPDATE_STATUS)) {

            statement.setString(1, status);
            statement.setLong(2, id);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось изменить статус стажировки", e
            );
        }
    }
}
