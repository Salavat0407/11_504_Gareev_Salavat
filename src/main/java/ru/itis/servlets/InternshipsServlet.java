package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Internship;
import ru.itis.services.InternshipService;

import java.io.IOException;
import java.util.List;

@WebServlet("/internships")
public class InternshipsServlet extends HttpServlet {

    private InternshipService internshipService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        internshipService = (InternshipService) config
                .getServletContext()
                .getAttribute("internshipService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        List<Internship> internships = internshipService.getAllInternships();

        request.setAttribute("internships", internships);

        request.getRequestDispatcher("/WEB-INF/views/internships.jsp").forward(request, response);
    }
}
