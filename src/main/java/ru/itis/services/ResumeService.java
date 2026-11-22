package ru.itis.services;

import ru.itis.dto.ResumeForm;
import ru.itis.models.Resume;

import java.io.InputStream;
import java.util.List;

public interface ResumeService {

    void createResume(ResumeForm form,
                      Long userId,
                      InputStream inputStream,
                      String originalFileName,
                      String contentType,
                      long size);

    List<Resume> getResumesByUserId(Long userId);

    Resume getResumeForOwner(long id, Long userId);
}
