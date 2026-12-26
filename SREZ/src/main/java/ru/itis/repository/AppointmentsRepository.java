package ru.itis.repository;

import ru.itis.models.Appointment;

import java.util.Optional;

public interface AppointmentsRepository {

    Appointment save(Appointment appointment);

    Optional<Appointment> findById(long id);
}
