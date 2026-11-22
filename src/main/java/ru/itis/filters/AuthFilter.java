package ru.itis.filters;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(filterName = "authFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;

        HttpServletResponse response = (HttpServletResponse) servletResponse;

        HttpSession session = request.getSession(false);

        boolean authenticated = session != null && Boolean.TRUE.equals(session.getAttribute("authenticated"));

        String path = request.getServletPath(); //какой адрес запросили

        boolean authPage = "/signIn".equals(path) || "/signUp".equals(path);

        boolean publicPage = authPage
                || "/home".equals(path)
                || "/logout".equals(path)
                || "/".equals(path)
                || path.isEmpty()
                || "/favicon.ico".equals(path) //иконка сайта
                || path.startsWith("/assets/"); //css и другие ресурсы сайта

        if (authenticated && authPage) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        if (!authenticated && !publicPage) {
            response.sendRedirect(request.getContextPath() + "/signIn");
            return;
        }

        filterChain.doFilter(request, response);
        /*
        (обращение Tomcat) продолжи обработку этого запроса: передай его следующему фильтру,
        а если их больше нет, то целевому сервлету
         */
    }
}
