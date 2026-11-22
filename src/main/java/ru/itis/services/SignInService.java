package ru.itis.services;

import ru.itis.models.User;

public interface SignInService {
    User signIn(String email, String password);
}
