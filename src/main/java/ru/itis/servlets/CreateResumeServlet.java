package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import ru.itis.dto.ResumeForm;
import ru.itis.repository.CategoriesRepository;
import ru.itis.services.ResumeService;

import java.io.IOException;
import java.io.InputStream;

@WebServlet("/student/resume/create")
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class CreateResumeServlet extends HttpServlet {

    private ResumeService resumeService;
    private CategoriesRepository categoriesRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        resumeService = (ResumeService) config.getServletContext().getAttribute("resumeService");

        categoriesRepository = (CategoriesRepository) config.getServletContext().getAttribute("categoriesRepository");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Long userId = (Long) request.getSession(false).getAttribute("userId");

        ResumeForm form;
        Part part;

        try {
            form = new ResumeForm(request.getParameter("title"), request.getParameter("categoryId"));

            part = request.getPart("file");

        } catch (IllegalStateException e) {
            response.setStatus(413); //превышен необходимый размер загрузки
            return;
        }

        request.setAttribute("form", form);

        if (part == null || part.getSize() == 0) {
            request.setAttribute("errorMessage", "Выберите PDF-файл");

            showForm(request, response);
            return;
        }

        try (InputStream inputStream = part.getInputStream()) {
            resumeService.createResume(
                    form,
                    userId,
                    inputStream,
                    part.getSubmittedFileName(),
                    part.getContentType(),
                    part.getSize()
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());

            showForm(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/student/resumes");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setAttribute("categories", categoriesRepository.findAll());

        request.getRequestDispatcher("/WEB-INF/views/createResume.jsp").forward(request, response);
    }
}
