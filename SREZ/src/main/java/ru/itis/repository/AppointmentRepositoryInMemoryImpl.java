package ru.itis.repository;

import ru.itis.models.Appointment;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AppointmentRepositoryInMemoryImpl
        implements AppointmentsRepository {

    private final Map<Long, Appointment> data = new HashMap<>();

    private long nextId = 1;

    @Override
    public synchronized Appointment save(Appointment appointment) {

        Appointment saved = new Appointment(
                nextId++,
                appointment.getClient(),
                appointment.getDoctor(),
                appointment.getDateTime()
        );

        data.put(saved.getId(), saved);

        return saved;
    }

    @Override
    public synchronized Optional<Appointment> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }
}
