package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ru.itis.models.User;
import ru.itis.services.SignInService;

import java.io.IOException;

@WebServlet("/signIn")
public class SignInServlet extends HttpServlet {

    private SignInService signInService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        signInService = (SignInService) config.getServletContext().getAttribute("signInService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/signIn.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user; //подготавливает переменную для пользователя, которого вернёт сервис.

        try {
            user = signInService.signIn(email, password);
        } catch (IllegalArgumentException e) {
            /*
            получаем текст ошибки и сохраняем его в запросе
             */
            request.setAttribute("errorMessage", e.getMessage());

            /*
            передаем этот запрос JSP
             */
            request.getRequestDispatcher("/WEB-INF/views/signIn.jsp").forward(request, response);

            return; //завершаем doPost(), чтобы код успешного входа не выполнился
        }

        HttpSession session = request.getSession(true);

        session.setAttribute("authenticated", true);
        session.setAttribute("userId", user.getId());
        session.setAttribute("role", user.getRole());

        response.sendRedirect(request.getContextPath() + "/home");
    }
}