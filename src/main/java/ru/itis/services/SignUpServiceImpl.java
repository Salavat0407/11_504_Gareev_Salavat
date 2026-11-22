package ru.itis.services;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import ru.itis.dto.SignUpForm;
import ru.itis.models.User;
import ru.itis.repository.UsersRepository;

public class SignUpServiceImpl implements SignUpService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public SignUpServiceImpl(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public void signUp(SignUpForm form) {
        /*
        Проверяем, что поля заполнены
         */
        if (form.getName() == null || form.getName().isBlank()
                || form.getEmail() == null || form.getEmail().isBlank()
                || form.getPassword() == null
                || form.getPassword().isBlank()) { //проверяем пустая ли строка или состоит только из пробелов

            throw new IllegalArgumentException(
                    "Заполните все обязательные поля"
            );
        }

        /*
        убираем пробелы по краям имени и email
         */
        String name = form.getName().trim();
        String email = form.getEmail().trim();

        /*
        Проверяем длину имени
         */
        if (name.length() > 100) {
            throw new IllegalArgumentException(
                    "Имя должно содержать не более 100 символов"
            );
        }

        /*
        Проверяем длину email
         */
        if (email.length() > 255) {
            throw new IllegalArgumentException(
                    "Email должен содержать не более 255 символов"
            );
        }

        /*
        Проверяем формат email
         */
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Введите корректный email"
            );
        }
        /*
        Проверяем на длину пароля
         */
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "Пароль слишком длинный. Используйте более короткий пароль"
            );
        }

        String role = form.getRole();

        if (!"STUDENT".equals(role) && !"EMPLOYER".equals(role)) {
            throw new IllegalArgumentException(
                    "Выберите тип аккаунта: студент или работодатель"
            );
        }
        /*
        Проверяем занят ли email
         */
        if (usersRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Пользователь с таким email уже существует"
            );
        }

        /*
        хешируем пароль
         */
        String passwordHash = passwordEncoder.encode(form.getPassword()); //получаем хэш пароля
        /*
        При входе будем проверять пароль методом matches()
         */
        User user = new User(
                null,
                name,
                email,
                passwordHash,
                role
        );

        usersRepository.save(user);
    }
}
