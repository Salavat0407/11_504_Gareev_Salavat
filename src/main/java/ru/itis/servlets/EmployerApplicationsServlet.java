package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Application;
import ru.itis.models.Internship;
import ru.itis.models.Resume;
import ru.itis.repository.ResumesRepository;
import ru.itis.services.ApplicationService;
import ru.itis.services.InternshipService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/employer/applications")
public class EmployerApplicationsServlet extends HttpServlet {

    private ApplicationService applicationService;
    private InternshipService internshipService;
    private ResumesRepository resumesRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        applicationService = (ApplicationService) config.getServletContext().getAttribute("applicationService");

        internshipService = (InternshipService) config.getServletContext().getAttribute("internshipService");

        resumesRepository = (ResumesRepository) config.getServletContext().getAttribute("resumesRepository");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long employerId = (Long) request.getSession(false).getAttribute("userId");

        long internshipId;

        try {
            internshipId = parseId(
                    request.getParameter("internshipId")
            );

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        List<Application> applications;

        try {
            applications = applicationService.getApplicationsForEmployer(internshipId, employerId);

        } catch (IllegalArgumentException e) {
            response.setStatus(403);
            return;
        }

        Internship internship = internshipService.getInternshipById(internshipId);

        Map<Long, Resume> resumes = new HashMap<>();

        for (Application application : applications) {
            Resume resume = resumesRepository
                    .findById(application.getResumeId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Резюме отклика не найдено"
                    ));

            resumes.put(resume.getId(), resume);
        }

        request.setAttribute("internship", internship);
        request.setAttribute("applications", applications);
        request.setAttribute("resumes", resumes);

        request.getRequestDispatcher("/WEB-INF/views/employerApplications.jsp").forward(request, response);
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указана стажировка"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректный ID стажировки"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }
    }
}
