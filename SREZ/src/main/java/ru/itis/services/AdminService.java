package ru.itis.services;

import ru.itis.DTO.AppointmentForm;
import ru.itis.DTO.VisitDocumentForm;

public interface AdminService {

    long createAppointment(AppointmentForm form);

    long addVisitDocument(VisitDocumentForm form);
}
