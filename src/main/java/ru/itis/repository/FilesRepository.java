package ru.itis.repository;

import ru.itis.models.FileInfo;

import java.util.Optional;

public interface FilesRepository {

    Long save(FileInfo fileInfo);

    Optional<FileInfo> findById(long id);

}
