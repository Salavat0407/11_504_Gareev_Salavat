package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.models.Company;
import ru.itis.services.CompanyService;

import java.io.IOException;
import java.util.List;

@WebServlet("/employer/companies")
public class MyCompaniesServlet extends HttpServlet {

    private CompanyService companyService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        companyService = (CompanyService) config.getServletContext().getAttribute("companyService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Long ownerUserId = (Long) session.getAttribute("userId");

        List<Company> companies = companyService.getCompaniesByOwnerId(ownerUserId);

        request.setAttribute("companies", companies); //впоследствии JSP найдет список по этому имени

        request.getRequestDispatcher("/WEB-INF/views/myCompanies.jsp").forward(request, response);
    }
}
