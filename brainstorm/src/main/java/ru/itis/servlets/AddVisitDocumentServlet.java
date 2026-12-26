package ru.itis.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.itis.DTO.VisitDocumentForm;
import ru.itis.services.AdminService;

import java.io.IOException;

@WebServlet("/admin/document/add")
public class AddVisitDocumentServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init() {
        adminService = (AdminService) getServletContext()
                .getAttribute("adminService");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain;charset=UTF-8");

        VisitDocumentForm form = new VisitDocumentForm(
                request.getParameter("appointmentId"),
                request.getParameter("result")
        );

        try {
            long id = adminService.addVisitDocument(form);

            response.setStatus(201);
            response.getWriter().println("documentId=" + id);

        } catch (IllegalArgumentException e) {

            response.setStatus(400);
            response.getWriter().println(e.getMessage());
        }
    }
}
