package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Category;
import ru.itis.models.Company;
import ru.itis.models.Internship;
import ru.itis.repository.CategoriesRepository;
import ru.itis.repository.CompaniesRepository;
import ru.itis.services.InternshipService;

import java.io.IOException;

@WebServlet("/internship")
public class InternshipServlet extends HttpServlet {

    private InternshipService internshipService;
    private CompaniesRepository companiesRepository;
    private CategoriesRepository categoriesRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        internshipService = (InternshipService) config.getServletContext().getAttribute("internshipService");

        companiesRepository = (CompaniesRepository) config.getServletContext().getAttribute("companiesRepository");

        categoriesRepository = (CategoriesRepository) config.getServletContext().getAttribute("categoriesRepository");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        long id;

        try {
            id = parseId(request.getParameter("id"));

        } catch (IllegalArgumentException e) {
            response.setStatus(400);
            return;
        }

        Internship internship;

        try {
            internship = internshipService.getInternshipById(id);

        } catch (IllegalArgumentException e) {
            response.setStatus(404);
            return;
        }

        Company company = companiesRepository
                .findById(internship.getCompanyId())
                .orElseThrow(() -> new IllegalStateException(
                        "Не найдена компания стажировки"
                ));

        Category category = categoriesRepository
                .findById(internship.getCategoryId())
                .orElseThrow(() -> new IllegalStateException(
                        "Не найдена категория стажировки"
                ));

        request.setAttribute("internship", internship);
        request.setAttribute("company", company);
        request.setAttribute("category", category);

        String applicationSuccess = (String) request.getSession(false).getAttribute("applicationSuccess");

        if (applicationSuccess != null) {
            request.setAttribute("applicationSuccess", applicationSuccess);

            request.getSession(false).removeAttribute("applicationSuccess");
        }

        request.getRequestDispatcher("/WEB-INF/views/internship.jsp").forward(request, response);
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
