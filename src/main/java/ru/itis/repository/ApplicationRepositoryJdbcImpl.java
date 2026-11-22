package ru.itis.repository;

import ru.itis.models.Application;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationRepositoryJdbcImpl
        implements ApplicationsRepository {

    private final DataSource dataSource;

    private static final String SQL_INSERT = """
            INSERT INTO applications
                (user_id, internship_id, resume_id, status, applied_at)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, user_id, internship_id,
                   resume_id, status, applied_at
            FROM applications
            WHERE id = ?
            """;

    private static final String SQL_EXISTS = """
            SELECT 1
            FROM applications
            WHERE user_id = ? AND internship_id = ?
            """;

    private static final String SQL_FIND_BY_USER_ID = """
            SELECT id, user_id, internship_id,
                   resume_id, status, applied_at
            FROM applications
            WHERE user_id = ?
            ORDER BY applied_at DESC, id DESC
            """;

    private static final String SQL_FIND_BY_INTERNSHIP_ID = """
            SELECT id, user_id, internship_id,
                   resume_id, status, applied_at
            FROM applications
            WHERE internship_id = ?
            ORDER BY applied_at DESC, id DESC
            """;

    private static final String SQL_UPDATE_STATUS = """
            UPDATE applications
            SET status = ?
            WHERE id = ?
            """;

    public ApplicationRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Application application) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_INSERT)) {

            statement.setLong(1, application.getUserId());
            statement.setLong(2, application.getInternshipId());
            statement.setLong(3, application.getResumeId());
            statement.setString(4, application.getStatus());
            statement.setTimestamp(
                    5,
                    Timestamp.valueOf(application.getAppliedAt())
            );

            statement.executeUpdate();

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Вы уже откликнулись на эту стажировку", e
                );
            }

            throw new IllegalStateException(
                    "Не удалось сохранить отклик", e
            );
        }
    }

    @Override
    public Optional<Application> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapApplication(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти отклик", e
            );
        }
    }

    @Override
    public boolean existsByUserIdAndInternshipId(
            long userId, long internshipId) {

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_EXISTS)) {

            statement.setLong(1, userId);
            statement.setLong(2, internshipId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось проверить наличие отклика", e
            );
        }
    }

    @Override
    public List<Application> findByUserId(long userId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_USER_ID)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<Application> applications = new ArrayList<>();

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }

                return applications;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить отклики пользователя", e
            );
        }
    }

    @Override
    public List<Application> findByInternshipId(long internshipId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL_FIND_BY_INTERNSHIP_ID
                     )) {

            statement.setLong(1, internshipId);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<Application> applications = new ArrayList<>();

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }

                return applications;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить отклики на стажировку", e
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
                    "Не удалось изменить статус отклика", e
            );
        }
    }

    private Application mapApplication(ResultSet resultSet)
            throws SQLException {

        return new Application(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getLong("internship_id"),
                resultSet.getLong("resume_id"),
                resultSet.getString("status"),
                resultSet.getTimestamp("applied_at").toLocalDateTime()
        );
    }
}
