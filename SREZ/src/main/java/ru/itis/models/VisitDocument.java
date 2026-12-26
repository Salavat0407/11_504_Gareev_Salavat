package ru.itis.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VisitDocument {

    private final Long id;
    private final Long appointmentId;
    private final String result;
}
