package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.services.ApplicationService;

import java.io.IOException;

@WebServlet("/employer/application/status")
public class ApplicationStatusServlet extends HttpServlet {

    private ApplicationService applicationService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        applicationService = (ApplicationService) config
                .getServletContext()
                .getAttribute("applicationService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain;charset=UTF-8");

        Long employerId = (Long) request.getSession(false).getAttribute("userId");

        try {
            long applicationId = parseId(
                    request.getParameter("applicationId")
            );

            String status = request.getParameter("status");

            applicationService.updateStatus(
                    applicationId,
                    status,
                    employerId
            );

            response.getWriter().println(status);

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            response.getWriter().write(e.getMessage());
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
