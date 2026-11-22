package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.dto.InternshipForm;
import ru.itis.repository.CategoriesRepository;
import ru.itis.services.CompanyService;
import ru.itis.services.InternshipService;

import java.io.IOException;

@WebServlet("/employer/internship/create")
public class  CreateInternshipServlet extends HttpServlet {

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
        showForm(request, response, authorId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Long authorId = (Long) request.getSession(false)
                .getAttribute("userId");

        InternshipForm form = new InternshipForm(
                request.getParameter("companyId"),
                request.getParameter("categoryId"),
                request.getParameter("title"),
                request.getParameter("description"),
                request.getParameter("deadline")
        );

        try {
            internshipService.createInternship(form, authorId);

        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("form", form);

            showForm(request, response, authorId);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/employer/internships");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Long authorId) throws ServletException, IOException {

        request.setAttribute("companies", companyService.getCompaniesByOwnerId(authorId));

        request.setAttribute("categories", categoriesRepository.findAll());

        request.getRequestDispatcher("/WEB-INF/views/createInternship.jsp").forward(request, response);
    }
}
