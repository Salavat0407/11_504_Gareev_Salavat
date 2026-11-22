package ru.itis.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import ru.itis.models.User;
import ru.itis.repository.UsersRepository;

import java.util.Optional;

public class SignInServiceImpl implements SignInService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public SignInServiceImpl(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public User signIn(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Введите email и пароль"
            );
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Пароль слишком длинный. Используйте более короткий пароль"
            );
        }
        Optional<User> optionalUser = usersRepository.findByEmail(email.trim());

        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException(
                    "Неверный email или пароль"
            );
        }

        User user = optionalUser.get();

        // передаем введенный пароль и сохраненный хеш и проверяем соответсвие с помощью matches
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Неверный email или пароль"
            );
        }

        return user; //далее сервлет сможет взять его id и role и сохранить их в сессии
    }
}
