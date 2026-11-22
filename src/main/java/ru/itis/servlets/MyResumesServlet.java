package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.models.Resume;
import ru.itis.services.ResumeService;

import java.io.IOException;
import java.util.List;

@WebServlet("/student/resumes")
public class MyResumesServlet extends HttpServlet {

    private ResumeService resumeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        resumeService = (ResumeService) config
                .getServletContext()
                .getAttribute("resumeService");
    }

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response) throws ServletException, IOException {

        Long userId = (Long) request.getSession(false).getAttribute("userId");

        List<Resume> resumes = resumeService.getResumesByUserId(userId);

        request.setAttribute("resumes", resumes);

        request.getRequestDispatcher("/WEB-INF/views/myResumes.jsp").forward(request, response);
    }
}
