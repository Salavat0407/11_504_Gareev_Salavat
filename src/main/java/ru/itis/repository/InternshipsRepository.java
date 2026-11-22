package ru.itis.repository;

import ru.itis.models.Internship;

import java.util.List;
import java.util.Optional;

public interface InternshipsRepository {

    void save(Internship internship); //добавить стажировку

    Optional<Internship> findById(long id); //поиск стажировки по айди

    List<Internship> findAll(); //получить все стажировки

    List<Internship> findByAuthorId(long authorId); //получить стажировки конкретного автора

    void update(Internship internship); //изменить существующую стажировку

    void deleteById(long id); //удалить стажировку

    void updateStatus(long id, String status); //возможность менять статус АДМИНУ
}
