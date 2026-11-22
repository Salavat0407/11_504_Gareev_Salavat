package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.dto.InternshipForm;
import ru.itis.models.Internship;
import ru.itis.repository.CategoriesRepository;
import ru.itis.services.CompanyService;
import ru.itis.services.InternshipService;

import java.io.IOException;

@WebServlet("/employer/internship/edit")
public class EditInternshipServlet extends HttpServlet {

    private InternshipService internshipService;
    private CompanyService companyService;
    private CategoriesRepository categoriesRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        internshipService = (InternshipService) config.getServletContext().getAttribute("internshipService");

        companyService = (CompanyService) config.getServletContext().getAttribute("companyService");

        categoriesRepository = (CategoriesRepository) config.getServletContext().getAttribute("categoriesRepository");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long authorId = (Long) request.getSession(false).getAttribute("userId");

        try {
            long id = parseId(request.getParameter("id"));

            Internship internship = internshipService.getInternshipForEditing(id, authorId);


            String deadline;

            if (internship.getDeadline() == null) {
                deadline = "";
            } else {
                deadline = internship.getDeadline().toString();
            }

            InternshipForm form = new InternshipForm(
                    internship.getCompanyId().toString(),
                    internship.getCategoryId().toString(),
                    internship.getTitle(),
                    internship.getDescription(),
                    deadline
            );

            request.setAttribute("internshipId", id);
            request.setAttribute("form", form);

            showForm(request, response, authorId);

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Long authorId = (Long) request.getSession(false).getAttribute("userId");

        long id;

        try {
            id = parseId(request.getParameter("id"));

            internshipService.getInternshipForEditing(id, authorId);

        } catch (IllegalArgumentException e) {
            response.setStatus(400); //400 - некорректный запрос
            return;
        }

        InternshipForm form = new InternshipForm(
                request.getParameter("companyId"),
                request.getParameter("categoryId"),
                request.getParameter("title"),
                request.getParameter("description"),
                request.getParameter("deadline")
        );

        try {
            internshipService.updateInternship(id, form, authorId);

        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("internshipId", id);
            request.setAttribute("form", form);

            showForm(request, response, authorId);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/employer/internships");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Long authorId) throws ServletException, IOException {
        request.setAttribute("companies", companyService.getCompaniesByOwnerId(authorId));

        request.setAttribute("categories", categoriesRepository.findAll()
        );

        request.getRequestDispatcher("/WEB-INF/views/editInternship.jsp").forward(request, response);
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
