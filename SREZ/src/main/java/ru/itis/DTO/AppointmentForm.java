package ru.itis.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AppointmentForm {

    private final String fullName;
    private final String phone;
    private final String doctor;
    private final String dateTime;
}