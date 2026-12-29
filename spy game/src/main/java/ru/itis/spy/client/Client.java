package ru.itis.spy.client;

import com.google.gson.JsonParseException;
import ru.itis.spy.protocol.JsonConverter;
import ru.itis.spy.protocol.Message;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class Client {
    private final Socket socket;
    private final BufferedReader bufferedReader;
    private final BufferedWriter bufferedWriter;

    public Client(Socket socket) throws IOException {
        this.socket = socket;
        this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public void sendMessage(Message message) {
        try {
            bufferedWriter.write(JsonConverter.toJson(message));
            bufferedWriter.newLine();
            bufferedWriter.flush();
        } catch (IOException e) {
            closeConnection();
            System.err.println("Не удалось отправить сообщение: " + e.getMessage());
        }
    }

    private void closeConnection() {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Не удалось закрыть соединение: " + e.getMessage());
        }
    }

    void readMessages(Consumer<Message> onMessage) throws IOException {
        String json;
        while ((json = bufferedReader.readLine()) != null) {
            Message message;
            try {
                message = JsonConverter.fromJson(json);
                if (message == null || message.getType() == null) {
                    throw new JsonParseException("Нет типа сообщения");
                }
            } catch (JsonParseException e) {
                message = new Message("ERROR");
                message.setText("Не удалось разобрать сообщение сервера");
            }
            onMessage.accept(message);
        }
    }
}
