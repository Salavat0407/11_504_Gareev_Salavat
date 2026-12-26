package ru.itis.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VisitDocumentForm {

    private final String appointmentId;
    private final String result;
}
