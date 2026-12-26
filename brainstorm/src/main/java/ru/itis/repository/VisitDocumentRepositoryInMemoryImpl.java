package ru.itis.repository;

import ru.itis.models.VisitDocument;

import java.util.HashMap;
import java.util.Map;

public class VisitDocumentRepositoryInMemoryImpl
        implements VisitDocumentsRepository {

    private final Map<Long, VisitDocument> data = new HashMap<>();

    private long nextId = 1;

    @Override
    public synchronized VisitDocument save(VisitDocument document) {

        VisitDocument saved = new VisitDocument(
                nextId++,
                document.getAppointmentId(),
                document.getResult()
        );

        data.put(saved.getId(), saved);

        return saved;
    }
}
