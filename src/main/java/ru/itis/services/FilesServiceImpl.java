package ru.itis.services;

import ru.itis.models.FileInfo;
import ru.itis.repository.FilesRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

public class FilesServiceImpl implements FilesService {

    private static final int MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final FilesRepository filesRepository;
    private final Path storageDirectory;

    public FilesServiceImpl(FilesRepository filesRepository, Path storageDirectory) {
        this.filesRepository = filesRepository;
        this.storageDirectory = storageDirectory;
    }

    @Override
    public Long saveFileToStorage(InputStream inputStream, String originalFileName, String contentType, long size) {
        if (inputStream == null) {
            throw new IllegalArgumentException("Выберите файл");
        }

        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IllegalArgumentException("Выберите файл");
        }

        String name = originalFileName.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).trim();

        if (name.isEmpty() || name.length() > 255) {
            throw new IllegalArgumentException(
                    "Некорректное имя файла"
            );
        }

        if (!name.toLowerCase(Locale.ROOT).endsWith(".pdf") || !"application/pdf".equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException(
                    "Загрузите файл в формате PDF"
            );
        }

        if (size <= 0 || size > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Размер файла должен быть от 1 байта до 5 МиБ"
            );
        }

        String storageFileName = UUID.randomUUID() + ".pdf";

        Path filePath = storageDirectory
                .resolve(storageFileName)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(filePath.getParent());

            Files.copy(inputStream, filePath);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось сохранить файл на диск", e
            );
        }

        FileInfo fileInfo = new FileInfo(
                null,
                name,
                filePath.toString(),
                null
        );

        return filesRepository.save(fileInfo);
    }

    @Override
    public void writeFileFromStorage(long fileId, OutputStream outputStream) throws IOException {

        FileInfo fileInfo = filesRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Файл не найден"
                ));

        Files.copy(Path.of(fileInfo.getFilePath()), outputStream);
    }
}