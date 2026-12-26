package ru.itis.listeners;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import ru.itis.repository.*;
import ru.itis.services.AdminService;
import ru.itis.services.AdminServiceImpl;

@WebListener
public class CustomServletContextListener
        implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {

        AdminService adminService = new AdminServiceImpl(
                new ClientRepositoryInMemoryImpl(),
                new AppointmentRepositoryInMemoryImpl(),
                new VisitDocumentRepositoryInMemoryImpl()
        );

        event.getServletContext()
                .setAttribute("adminService", adminService);
    }
}
