package ru.itis.repository;

import ru.itis.models.FileInfo;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class FilesRepositoryJdbcImpl implements FilesRepository {

    private final DataSource dataSource;

    private static final String SQL_INSERT = """
            INSERT INTO files (original_file_name, file_path)
            VALUES (?, ?)
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, original_file_name, file_path, uploaded_at
            FROM files
            WHERE id = ?
            """;

    public FilesRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Long save(FileInfo fileInfo) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SQL_INSERT,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(1, fileInfo.getOriginalFileName());
            statement.setString(2, fileInfo.getFilePath());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }

                throw new IllegalStateException(
                        "База данных не вернула ID файла"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить сведения о файле", e
            );
        }
    }

    @Override
    public Optional<FileInfo> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapFileInfo(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти файл по ID", e
            );
        }
    }

    private FileInfo mapFileInfo(ResultSet resultSet) throws SQLException {

        return new FileInfo(
                resultSet.getLong("id"),
                resultSet.getString("original_file_name"),
                resultSet.getString("file_path"),
                resultSet.getTimestamp("uploaded_at").toLocalDateTime()
        );
    }
}
