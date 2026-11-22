package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.models.Internship;
import ru.itis.services.InternshipService;

import java.io.IOException;
import java.util.List;

@WebServlet("/employer/internships")
public class MyInternshipsServlet extends HttpServlet {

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

        HttpSession session = request.getSession(false);

        Long authorId = (Long) session.getAttribute("userId");

        String deleteError = (String) session.getAttribute("deleteError");

        if (deleteError != null) {
            request.setAttribute("deleteError", deleteError);
            session.removeAttribute("deleteError");
        }

        List<Internship> internships = internshipService.getInternshipsByAuthorId(authorId);

        request.setAttribute("internships", internships);

        request.getRequestDispatcher("/WEB-INF/views/myInternships.jsp").forward(request, response);
    }
}
