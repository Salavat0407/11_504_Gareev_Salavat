package ru.itis.repository;

import ru.itis.models.Client;

import java.util.ArrayList;
import java.util.List;

public class ClientRepositoryInMemoryImpl
        implements ClientsRepository {

    private final List<Client> clients = new ArrayList<>();
    private long nextId = 1;

    @Override
    public synchronized Client findOrCreate(String fullName,
                                            String phone) {

        for (Client client : clients) {
            if (client.getFullName().equalsIgnoreCase(fullName)
                    && client.getPhone().equals(phone)) {
                return client;
            }
        }

        Client client = new Client(nextId++, fullName, phone);

        clients.add(client);

        return client;
    }
}
