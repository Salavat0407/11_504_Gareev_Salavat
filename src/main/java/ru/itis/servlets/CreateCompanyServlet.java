package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.dto.CompanyForm;
import ru.itis.services.CompanyService;

import java.io.IOException;

@WebServlet("/employer/company/create")
public class CreateCompanyServlet extends HttpServlet {

    private CompanyService companyService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        companyService = (CompanyService) config.getServletContext().getAttribute("companyService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/createCompany.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Long ownerUserId = null;

        if (session != null) {
            ownerUserId = (Long) session.getAttribute("userId");
        }

        CompanyForm form = new CompanyForm(
                request.getParameter("name"),
                request.getParameter("description"),
                request.getParameter("website")
        );

        try {
            companyService.createCompany(form, ownerUserId);

        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/createCompany.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/employer/companies");
    }
}