package ru.itis.listeners;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import org.springframework.jdbc.datasource.DriverManagerDataSource;
import ru.itis.repository.*;
import ru.itis.services.InternshipService;
import ru.itis.services.InternshipServiceImpl;
import ru.itis.services.*;

import java.nio.file.Path;

@WebListener
public class CustomServletContextListener implements ServletContextListener {

    private static final String DB_USERNAME = "postgres";
    private static final String DB_PASSWORD = "YOUR_DB_PASSWORD";
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/interntrack";;
    private static final String DB_DRIVER = "org.postgresql.Driver";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext servletContext = event.getServletContext();

        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        dataSource.setDriverClassName(DB_DRIVER);
        dataSource.setUrl(DB_URL);
        dataSource.setUsername(DB_USERNAME);
        dataSource.setPassword(DB_PASSWORD);

        UsersRepository usersRepository = new UserRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("usersRepository", usersRepository);

        SignUpService signUpService = new SignUpServiceImpl(usersRepository);

        servletContext.setAttribute("signUpService", signUpService);

        SignInService signInService = new SignInServiceImpl(usersRepository);

        servletContext.setAttribute("signInService", signInService);

        CompaniesRepository companiesRepository = new CompanyRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("companiesRepository", companiesRepository);

        CompanyService companyService = new CompanyServiceImpl(companiesRepository);

        servletContext.setAttribute("companyService", companyService);

        InternshipsRepository internshipsRepository = new InternshipRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("internshipsRepository", internshipsRepository);

        CategoriesRepository categoriesRepository = new CategoryRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("categoriesRepository", categoriesRepository);

        InternshipService internshipService = new InternshipServiceImpl(
                        internshipsRepository,
                        companiesRepository,
                        categoriesRepository
        );

        servletContext.setAttribute("internshipService", internshipService);

        FilesRepository filesRepository = new FilesRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("filesRepository", filesRepository);

        ResumesRepository resumesRepository = new ResumeRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("resumesRepository", resumesRepository);

        Path storageDirectory = Path.of(
                System.getProperty("user.home"),
                "StudentCareerUploads"
        );

        FilesService filesService = new FilesServiceImpl(
                        filesRepository,
                        storageDirectory
        );

        servletContext.setAttribute("filesService", filesService
        );

        ResumeService resumeService = new ResumeServiceImpl(
                        resumesRepository,
                        categoriesRepository,
                        filesService
        );

        servletContext.setAttribute("resumeService", resumeService);

        ApplicationsRepository applicationsRepository = new ApplicationRepositoryJdbcImpl(dataSource);

        servletContext.setAttribute("applicationsRepository", applicationsRepository);

        ApplicationService applicationService = new ApplicationServiceImpl(
                        applicationsRepository,
                        internshipsRepository,
                        resumesRepository
        );

        servletContext.setAttribute("applicationService", applicationService);

        AdminService adminService = new AdminServiceImpl(internshipsRepository);

        servletContext.setAttribute("adminService", adminService);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }
}