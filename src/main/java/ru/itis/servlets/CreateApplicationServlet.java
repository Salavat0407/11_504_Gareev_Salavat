package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Internship;
import ru.itis.services.ApplicationService;
import ru.itis.services.InternshipService;
import ru.itis.services.ResumeService;

import java.io.IOException;

@WebServlet("/student/application/create")
public class CreateApplicationServlet extends HttpServlet {

    private ApplicationService applicationService;
    private InternshipService internshipService;
    private ResumeService resumeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        applicationService = (ApplicationService) config.getServletContext().getAttribute("applicationService");

        internshipService = (InternshipService) config.getServletContext().getAttribute("internshipService");

        resumeService = (ResumeService) config.getServletContext().getAttribute("resumeService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long userId = (Long) request.getSession(false).getAttribute("userId");

        long internshipId;

        try {
            internshipId = parseId(request.getParameter("internshipId"));

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        showForm(request, response, internshipId, userId);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Long userId = (Long) request.getSession(false)
                .getAttribute("userId");

        long internshipId;

        try {
            internshipId = parseId(
                    request.getParameter("internshipId")
            );

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        try {
            long resumeId = parseId(
                    request.getParameter("resumeId")
            );

            applicationService.submitApplication(
                    internshipId,
                    resumeId,
                    userId
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());

            showForm(request, response, internshipId, userId);
            return;
        }

        request.getSession(false).setAttribute("applicationSuccess", "Отклик успешно отправлен");

        response.sendRedirect(request.getContextPath() + "/internship?id=" + internshipId);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          long internshipId,
                          Long userId)
            throws ServletException, IOException {

        Internship internship;

        try {
            internship = internshipService.getInternshipById(internshipId);

        } catch (IllegalArgumentException e) {
            response.setStatus(404); //стажировка не найдена
            return;
        }

        request.setAttribute("internship", internship);

        request.setAttribute(
                "resumes",
                resumeService.getResumesByUserId(userId)
        );

        request.getRequestDispatcher("/WEB-INF/views/createApplication.jsp").forward(request, response);
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Выберите стажировку и резюме"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректный идентификатор"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный идентификатор"
            );
        }
    }
}
