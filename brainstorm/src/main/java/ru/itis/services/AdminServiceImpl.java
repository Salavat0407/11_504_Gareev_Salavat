package ru.itis.services;

import ru.itis.DTO.*;
import ru.itis.models.*;
import ru.itis.repository.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class AdminServiceImpl implements AdminService {

    private final ClientsRepository clients;
    private final AppointmentsRepository appointments;
    private final VisitDocumentsRepository documents;

    public AdminServiceImpl(ClientsRepository clients,
                            AppointmentsRepository appointments,
                            VisitDocumentsRepository documents) {
        this.clients = clients;
        this.appointments = appointments;
        this.documents = documents;
    }

    @Override
    public long createAppointment(AppointmentForm form) {

        String name = required(form.getFullName(), "Введите ФИО");
        String phone = required(form.getPhone(), "Введите телефон");
        String doctor = required(form.getDoctor(), "Укажите врача");

        String value = required(
                form.getDateTime(),
                "Укажите дату и время"
        );

        LocalDateTime dateTime;

        try {
            dateTime = LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Пример даты и времени — 2027-01-15T10:30"
            );
        }

        Client client = clients.findOrCreate(name, phone);

        Appointment appointment = new Appointment(
                null,
                client,
                doctor,
                dateTime
        );

        return appointments.save(appointment).getId();
    }

    @Override
    public long addVisitDocument(VisitDocumentForm form) {

        String result = required(
                form.getResult(),
                "Введите результат приёма"
        );

        long id;

        try {
            id = Long.parseLong(
                    required(form.getAppointmentId(), "Укажите ID записи")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректный ID записи"
            );
        }

        Appointment appointment = appointments.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Запись не найдена"
                ));

        VisitDocument document = new VisitDocument(
                null,
                appointment.getId(),
                result
        );

        return documents.save(document).getId();
    }

    private String required(String value, String message) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }

        return value.trim();
    }
}
