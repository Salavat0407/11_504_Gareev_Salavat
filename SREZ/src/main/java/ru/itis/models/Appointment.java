package ru.itis.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Appointment {

    private final Long id;
    private final Client client;
    private final String doctor;
    private final LocalDateTime dateTime;
}
