package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Resume;
import ru.itis.services.FilesService;
import ru.itis.services.ResumeService;

import java.io.IOException;
import java.nio.file.NoSuchFileException;

@WebServlet("/student/resume/file")
public class ResumeFileServlet extends HttpServlet {

    private ResumeService resumeService;
    private FilesService filesService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        resumeService = (ResumeService) config.getServletContext().getAttribute("resumeService");

        filesService = (FilesService) config.getServletContext().getAttribute("filesService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long userId = (Long) request.getSession(false).getAttribute("userId");

        long resumeId;

        try {
            resumeId = parseId(request.getParameter("id"));

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        Resume resume;

        try {
            resume = resumeService.getResumeForOwner(
                    resumeId, userId
            );

        } catch (IllegalArgumentException e) {
            response.setStatus(403); //резюме недоступно
            return;
        }

        response.setContentType("application/pdf");

        response.setHeader("Content-Disposition", "inline; filename=\"resume.pdf\"");

        try {
            filesService.writeFileFromStorage(resume.getFileId(), response.getOutputStream());

        } catch (IllegalArgumentException | NoSuchFileException e) {
            response.setStatus(404); //файл не найден
        }
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан ID резюме"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректный ID резюме"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный ID резюме"
            );
        }
    }
}
