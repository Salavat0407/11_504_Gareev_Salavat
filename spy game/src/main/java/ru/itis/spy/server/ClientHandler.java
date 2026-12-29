package ru.itis.spy.server;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final int connectionId;
    private final Server server;
    private final Socket socket;
    private final BufferedReader bufferedReader;
    private final BufferedWriter bufferedWriter;

    public ClientHandler(Socket socket, Server server, int connectionId) throws IOException {
        this.connectionId = connectionId;
        this.socket = socket;
        this.server = server;
        this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        server.addClient(this);
    }

    int getConnectionId() {
        return connectionId;
    }

    void sendMessage(String json) {
        try {
            bufferedWriter.write(json);
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } catch (IOException e) {
            closeConnection();
        }
    }

    void closeConnection() {
        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            String json;
            while ((json = bufferedReader.readLine()) != null) {
                server.processMessage(this, json);
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                e.printStackTrace();
            }
        } finally {
            closeConnection();
            server.removeClient(this);
        }
    }
}
