package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Application;
import ru.itis.models.Internship;
import ru.itis.services.ApplicationService;
import ru.itis.services.InternshipService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/applications")
public class MyApplicationsServlet extends HttpServlet {

    private ApplicationService applicationService;
    private InternshipService internshipService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        applicationService = (ApplicationService) config
                .getServletContext()
                .getAttribute("applicationService");

        internshipService = (InternshipService) config
                .getServletContext()
                .getAttribute("internshipService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Long userId = (Long) request.getSession(false).getAttribute("userId");

        List<Application> applications = applicationService.getApplicationsByUserId(userId);

        Map<Long, Internship> internships = new HashMap<>();

        for (Application application : applications) {
            Internship internship = internshipService.getInternshipById(application.getInternshipId());
            internships.put(internship.getId(), internship);
        }

        request.setAttribute("applications", applications);
        request.setAttribute("internships", internships);

        request.getRequestDispatcher("/WEB-INF/views/myApplications.jsp").forward(request, response);
    }
}
