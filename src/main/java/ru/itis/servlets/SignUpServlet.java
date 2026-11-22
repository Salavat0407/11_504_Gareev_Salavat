package ru.itis.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.itis.dto.SignUpForm;
import ru.itis.services.SignUpService;

import java.io.IOException;

@WebServlet("/signUp")
public class SignUpServlet extends HttpServlet {

    private SignUpService signUpService;

    /*
    Получаем готовый сервис. Tomcat вызывает этот метод при инициализации сервлета.
    В этом методе мы получаем объект, который ранее создал listener.
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        signUpService = (SignUpService) config.getServletContext().getAttribute("signUpService");
    }

    /*

     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/signUp.jsp").forward(request, response); //передаем запрос странице регистрации
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        SignUpForm form = new SignUpForm(
                request.getParameter("name"),
                request.getParameter("email"),
                request.getParameter("password"),
                request.getParameter("role")
        );

        try {
            signUpService.signUp(form);
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());

            request.getRequestDispatcher("/WEB-INF/views/signUp.jsp").forward(request, response);

            return;
        }

        response.sendRedirect(request.getContextPath() + "/signIn"); //после создания аккаунта перебрасываем его на страницу входа
    }
}