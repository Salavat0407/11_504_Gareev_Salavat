package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.services.AdminService;

import java.io.IOException;

@WebServlet("/admin/internships")
public class AdminInternshipsServlet extends HttpServlet {

    private AdminService adminService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        adminService = (AdminService) config.getServletContext().getAttribute("adminService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        String message = (String) session.getAttribute("adminMessage");

        if (message != null) {
            request.setAttribute("adminMessage", message);
            session.removeAttribute("adminMessage");
        }

        request.setAttribute("internships", adminService.getAllInternships());

        request.getRequestDispatcher("/WEB-INF/views/adminInternships.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        try {
            long id = parseId(request.getParameter("id"));

            String status = request.getParameter("status");

            adminService.updateInternshipStatus(id, status);

            session.setAttribute("adminMessage", "Статус стажировки обновлён");

        } catch (IllegalArgumentException e) {
            session.setAttribute("adminMessage", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/internships"
        );
    }

    private long parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан ID стажировки"
            );
        }

        try {
            long id = Long.parseLong(value.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Некорректный ID стажировки"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный ID стажировки"
            );
        }
    }
}