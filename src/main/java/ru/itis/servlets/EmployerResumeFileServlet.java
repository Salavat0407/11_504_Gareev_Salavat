package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Application;
import ru.itis.models.Resume;
import ru.itis.repository.ResumesRepository;
import ru.itis.services.ApplicationService;
import ru.itis.services.FilesService;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

@WebServlet("/employer/application/resume")
public class EmployerResumeFileServlet extends HttpServlet {

    private ApplicationService applicationService;
    private ResumesRepository resumesRepository;
    private FilesService filesService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        applicationService = (ApplicationService) config.getServletContext().getAttribute("applicationService");

        resumesRepository = (ResumesRepository) config.getServletContext().getAttribute("resumesRepository");

        filesService = (FilesService) config.getServletContext().getAttribute("filesService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long employerId = (Long) request.getSession(false).getAttribute("userId");

        long applicationId;

        try {
            applicationId = parseId(request.getParameter("id"));

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        Application application;

        try {
            application = applicationService.getApplicationForEmployer(applicationId, employerId);

        } catch (IllegalArgumentException e) {
            response.setStatus(403); //отклик недоступен
            return;
        }

        Resume resume = resumesRepository.findById(application.getResumeId()).orElse(null);

        if (resume == null) {
            response.setStatus(404); //резюме не найдено
            return;
        }

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "inline; filename=\"resume.pdf\""
        );

        try {
            filesService.writeFileFromStorage(resume.getFileId(), response.getOutputStream());

        } catch (IllegalArgumentException | NoSuchFileException e) {
            response.setStatus(404); //резюме не найдено
        }
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан ID отклика"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректный ID отклика"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный ID отклика"
            );
        }
    }
}
