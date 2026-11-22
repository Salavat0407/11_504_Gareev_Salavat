package ru.itis.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface FilesService {

    Long saveFileToStorage(InputStream inputStream,
                           String originalFileName,
                           String contentType,
                           long size);

    void writeFileFromStorage(long fileId, OutputStream outputStream)
            throws IOException;
}
