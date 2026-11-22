package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.services.InternshipService;

import java.io.IOException;

@WebServlet("/employer/internship/delete")
public class DeleteInternshipServlet extends HttpServlet {

    private InternshipService internshipService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        internshipService = (InternshipService) config.getServletContext().getAttribute("internshipService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Long authorId = (Long) request.getSession(false).getAttribute("userId");

        long id;

        try {
            id = parseId(request.getParameter("id"));

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        /*
        пытаемся отловить ошибку
         */
        try {
            internshipService.deleteInternship(id, authorId);

        } catch (IllegalArgumentException e) {
            request.getSession(false).setAttribute("deleteError", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/employer/internships");
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан ID стажировки"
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
