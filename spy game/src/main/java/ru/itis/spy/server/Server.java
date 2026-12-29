package ru.itis.spy.server;

import com.google.gson.JsonParseException;
import ru.itis.spy.protocol.Delivery;
import ru.itis.spy.protocol.JsonConverter;
import ru.itis.spy.protocol.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private static final int PORT = 5000;
    private final ServerSocket serverSocket;
    private final List<ClientHandler> clientHandlers = new CopyOnWriteArrayList<>();
    private final Room room = new Room();
    private final Timer timer = new Timer(true);
    private TimerTask timeout;

    public Server(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    public void startServer() throws IOException {
        int nextConnectionId = 1;
        try {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                try {
                    ClientHandler handler = new ClientHandler(socket, this, nextConnectionId++);
                    new Thread(handler).start();
                } catch (IOException e) {
                    socket.close();
                    System.err.println("Не удалось подключить клиента");
                }
            }
        } finally {
            for (ClientHandler handler : clientHandlers) {
                handler.closeConnection();
            }
            synchronized (this) {
                timer.cancel();
            }
        }
    }

    void addClient(ClientHandler handler) {
        clientHandlers.add(handler);
    }

    synchronized void removeClient(ClientHandler handler) {
        if (clientHandlers.remove(handler)) {
            deliver(room.leave(handler.getConnectionId()));
        }
    }

    synchronized void processMessage(ClientHandler handler, String json) {
        int id = handler.getConnectionId();
        try {
            Message message = JsonConverter.fromClientJson(json);
            deliver(room.handle(id, message));
        } catch (JsonParseException e) {
            Message error = new Message("ERROR");
            error.setText("Неверный формат сообщения");
            deliver(List.of(new Delivery(error, id)));
        }
    }

    private synchronized void onTimeout(int gameId, int step) {
        deliver(room.onTimeout(gameId, step));
    }

    private void deliver(List<Delivery> deliveries) {
        for (Delivery delivery : deliveries) {
            Message message = delivery.getMessage();
            Integer toId = delivery.getToId();
            if (toId == null && !canBroadcast(message.getType())) {
                System.err.println("Для этого сообщения нужен получатель");
                continue;
            }
            String json = JsonConverter.toJson(message);
            for (ClientHandler recipient : clientHandlers) {
                int id = recipient.getConnectionId();
                if (toId == null ? room.contains(id) : toId == id) {
                    recipient.sendMessage(json);
                }
            }
            updateTimer(message);
        }
    }

    private boolean canBroadcast(String type) {
        return switch (type) {
            case "QUESTION", "ANSWER", "CHAT", "PHASE", "RESULT" -> true;
            default -> false;
        };
    }

    private void updateTimer(Message message) {
        String type = message.getType();
        if (!"PHASE".equals(type) && !"RESULT".equals(type) && !"ROOM_STATE".equals(type)) {
            return;
        }
        if (timeout != null) {
            timeout.cancel();
            timeout = null;
        }
        if ("PHASE".equals(type) && !serverSocket.isClosed()) {
            int gameId = message.getGameId();
            int step = message.getStep();
            timeout = new TimerTask() {
                @Override
                public void run() {
                    onTimeout(gameId, step);
                }
            };
            timer.schedule(timeout, message.getSeconds() * 1000L);
        }
    }

    public static void main(String[] args) throws IOException {
        try (ServerSocket socket = new ServerSocket(PORT)) {
            new Server(socket).startServer();
        }
    }
}
