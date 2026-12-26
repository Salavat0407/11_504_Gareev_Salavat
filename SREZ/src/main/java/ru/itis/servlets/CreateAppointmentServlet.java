package ru.itis.servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.itis.DTO.AppointmentForm;
import ru.itis.services.AdminService;

import java.io.IOException;

@WebServlet("/admin/appointment/create")
public class CreateAppointmentServlet extends HttpServlet {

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

        AppointmentForm form = new AppointmentForm(
                request.getParameter("fullName"),
                request.getParameter("phone"),
                request.getParameter("doctor"),
                request.getParameter("dateTime")
        );

        try {
            long id = adminService.createAppointment(form);

            response.setStatus(201);
            response.getWriter().println("appointmentId=" + id);

        } catch (IllegalArgumentException e) {

            response.setStatus(400);
            response.getWriter().println(e.getMessage());
        }
    }
}
