package ru.itis.repository;

import ru.itis.models.Company;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompanyRepositoryJdbcImpl implements CompaniesRepository {

    private final DataSource dataSource;

    private static final String SQL_INSERT_COMPANY = """
            INSERT INTO companies (owner_user_id, name, description, website)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SQL_FIND_BY_ID = """
            SELECT id, owner_user_id, name, description, website
            FROM companies
            WHERE id = ?
            """;

    private static final String SQL_FIND_BY_OWNER_ID = """
            SELECT id, owner_user_id, name, description, website
            FROM companies
            WHERE owner_user_id = ?
            ORDER BY id
            """;

    public CompanyRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Company company) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_INSERT_COMPANY)) {

            statement.setLong(1, company.getOwnerUserId());
            statement.setString(2, company.getName());
            statement.setString(3, company.getDescription());
            statement.setString(4, company.getWebsite());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить компанию", e
            );
        }
    }

    @Override
    public Optional<Company> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapCompany(resultSet));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось найти компанию по id", e
            );
        }
    }

    @Override
    public List<Company> findByOwnerId(long ownerUserId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_FIND_BY_OWNER_ID)) {

            statement.setLong(1, ownerUserId);

            try (ResultSet resultSet = statement.executeQuery()) {
                List<Company> companies = new ArrayList<>();

                while (resultSet.next()) {
                    companies.add(mapCompany(resultSet));
                }

                return companies;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Не удалось получить компании владельца", e
            );
        }
    }

    private Company mapCompany(ResultSet resultSet) throws SQLException {
        return new Company(
                resultSet.getLong("id"),
                resultSet.getLong("owner_user_id"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getString("website")
        );
    }
}
