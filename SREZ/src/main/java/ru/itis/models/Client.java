package ru.itis.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Client {

    private final Long id;
    private final String fullName;
    private final String phone;
}
