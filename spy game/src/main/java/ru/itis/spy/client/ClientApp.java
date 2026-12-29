package ru.itis.spy.client;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.bootstrapfx.BootstrapFX;
import ru.itis.spy.client.table.GameView;
import ru.itis.spy.client.ui.LobbyView;
import ru.itis.spy.client.ui.LoginView;
import ru.itis.spy.client.ui.ResultView;
import ru.itis.spy.client.ui.VoteView;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ClientApp extends Application {
    private Scene scene;
    private LoginView login;
    private final BorderPane room = new BorderPane();
    private final Label playerInfo = new Label();
    private final Label error = new Label();
    private Message state;
    private GameView game;
    private VoteView vote;
    private ResultView result;
    private Socket socket;
    private Client client;
    private final PauseTransition loginTimeout = new PauseTransition(Duration.seconds(10));

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        login = new LoginView();
        login.getCreateButton().setOnAction(e -> connect(true));
        login.getJoinButton().setOnAction(e -> connect(false));
        login.getCodeInput().setOnAction(e -> connect(false));
        loginTimeout.setOnFinished(e -> disconnect("Сервер не ответил. Проверьте адрес и порт."));
        scene = new Scene(login.getRoot(), 940, 640);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
        scene.getStylesheets().add(getClass().getResource("/spy.css").toExternalForm());
        setupRoom();
        stage.setTitle("Шпион");
        stage.setMinWidth(810);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
        login.getNameInput().requestFocus();
    }

    private void setupRoom() {
        Label title = new Label("ШПИОН");
        title.getStyleClass().add("brand");
        playerInfo.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(playerInfo, Priority.ALWAYS);
        Button exit = new Button("Выйти");
        exit.getStyleClass().addAll("btn", "leave");
        exit.setOnAction(e -> disconnect(""));
        HBox header = new HBox(24, title, playerInfo, exit);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        room.setTop(header);
        error.getStyleClass().add("notice");
        error.setMaxWidth(Double.MAX_VALUE);
        error.managedProperty().bind(error.visibleProperty());
        error.setVisible(false);
        room.setBottom(error);
    }

    private void connect(boolean create) {
        if (socket != null || !login.validateFields(create)) {
            return;
        }
        String address = login.getAddressInput().getText().strip();
        int port = Integer.parseInt(login.getPortInput().getText().strip());
        Message request = new Message(create ? "CREATE_ROOM" : "JOIN_ROOM");
        request.setName(login.getNameInput().getText().strip());
        if (!create) {
            request.setCode(login.getCodeInput().getText().strip());
        }
        login.setBusy(true);
        loginTimeout.playFromStart();
        Socket connection = new Socket();
        socket = connection;
        Thread reader = new Thread(() -> listen(connection, address, port, request));
        reader.setDaemon(true);
        reader.start();
    }

    private void listen(Socket connection, String address, int port, Message request) {
        try (connection) {
            connection.connect(new InetSocketAddress(address, port), 5000);
            Client connected = new Client(connection);
            connected.sendMessage(request);
            connected.readMessages(message -> Platform.runLater(() -> {
                if (socket == connection) {
                    if (state == null) {
                        if (!"ROOM_STATE".equals(message.getType()) && !"ERROR".equals(message.getType())) {
                            disconnect("Сервер не подтвердил вход в комнату.");
                            return;
                        }
                        client = connected;
                        loginTimeout.stop();
                    }
                    onMessage(message);
                }
            }));
        } catch (IOException e) {
            if (!connection.isConnected()) {
                System.err.println("Ошибка подключения к " + address + ": " + e.getMessage());
            }
        } finally {
            Platform.runLater(() -> {
                if (socket == connection) {
                    disconnect(state == null ? "Не удалось подключиться. Проверьте адрес и порт."
                            : "Связь с сервером потеряна. Войдите снова.");
                }
            });
        }
    }

    private void onMessage(Message message) {
        if ("ERROR".equals(message.getType())) {
            showError(message);
            return;
        }
        error.setVisible(false);
        switch (message.getType()) {
            case "ROOM_STATE" -> showLobby(message);
            case "ROLE" -> {
                game = new GameView(state.getSelfId(), state.getPlayers(), client::sendMessage);
                game.onMessage(message);
                room.setCenter(game.getRoot());
            }
            case "PHASE" -> {
                if ("VOTE".equals(message.getPhase())) {
                    clearRound();
                    vote = new VoteView(state.getSelfId(), state.getPlayers(), message, client::sendMessage);
                    room.setCenter(vote.getRoot());
                } else {
                    game.onMessage(message);
                }
            }
            case "QUESTION", "ANSWER", "CHAT" -> game.onMessage(message);
            case "VOTE_STATUS" -> vote.onMessage(message);
            case "RESULT" -> {
                clearRound();
                result = new ResultView(message, state.getPlayers(), client::sendMessage);
                room.setCenter(result.getRoot());
            }
        }
    }

    private void showLobby(Message message) {
        clearRound();
        state = message;
        if (scene.getRoot() != room) {
            scene.setRoot(room);
        }
        for (Player player : state.getPlayers()) {
            if (player.getId() == state.getSelfId()) {
                playerInfo.setText("Комната " + state.getCode() + "     /     " + player.getName());
            }
        }
        LobbyView lobby = new LobbyView(state);
        lobby.getReadyButton().setOnAction(e -> {
            Message ready = new Message("SET_READY");
            ready.setReady(!lobby.isReady());
            client.sendMessage(ready);
        });
        lobby.getStartButton().setOnAction(e -> client.sendMessage(new Message("START_GAME")));
        room.setCenter(lobby.getRoot());
    }

    private void showError(Message message) {
        if (state == null) {
            disconnect(message.getText());
            return;
        }
        if (vote != null) {
            vote.onMessage(message);
            return;
        }
        if (game != null) {
            game.onMessage(message);
        }
        if (result != null) {
            result.enableReturn();
        }
        error.setText(message.getText());
        error.setVisible(true);
    }

    private void clearRound() {
        if (game != null) {
            game.dispose();
            game = null;
        }
        if (vote != null) {
            vote.dispose();
            vote = null;
        }
        result = null;
    }

    private void disconnect(String reason) {
        closeSocket();
        clearRound();
        state = null;
        room.setCenter(null);
        error.setVisible(false);
        scene.setRoot(login.getRoot());
        login.setBusy(false);
        login.showError(reason);
    }

    private void closeSocket() {
        loginTimeout.stop();
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
            socket = null;
            client = null;
        }
    }

    @Override
    public void stop() {
        closeSocket();
        clearRound();
    }
}
