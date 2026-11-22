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

@WebFilter(
        filterName = "rolesFilter",
        urlPatterns = {
                "/student/*",
                "/employer/*",
                "/admin/*"
        }
)
public class RolesFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;

        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String role;

        HttpSession session = request.getSession(false);

        if (session == null) {
            role = null;
        } else {
            role = (String) session.getAttribute("role");
        }

        String path = request.getServletPath();
        String requiredRole;

        if (path.startsWith("/admin")) {
            requiredRole = "ADMIN";
        } else if (path.startsWith("/employer")) {
            requiredRole = "EMPLOYER";
        } else {
            requiredRole = "STUDENT";
        }

        if (!requiredRole.equals(role)) {
            response.setStatus(403);
            return;
        }

        filterChain.doFilter(request, response);
    }
}