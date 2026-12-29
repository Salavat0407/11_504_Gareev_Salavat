package ru.itis.spy.client.table;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import lombok.Getter;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

public class GameView {
    private final int selfId;
    private final List<Player> players;
    private final Consumer<Message> send;

    @Getter
    private final BorderPane root;
    private final RoleCard roleCard;
    private final VBox playerButtons = new VBox(4);
    private final TextArea chatArea;
    private final TextField messageInput;
    private final Button sendButton;
    private final Label phaseLabel;
    private final Label timerLabel;
    private final Label targetLabel;
    private final Timeline timer;
    private int secondsRemaining;
    private int gameId;
    private int step;
    private String phase;
    private Integer activeId;
    private List<Integer> targetIds;
    private Integer selectedTargetId;
    private boolean isSpy;
    private final TextField guessInput;
    private final Button guessButton;
    private final HBox guessBox;

    public GameView(int selfId, List<Player> players, Consumer<Message> send) {
        this.selfId = selfId;
        this.players = players;
        this.send = send;
        targetLabel = new Label();
        root = new BorderPane();
        roleCard = new RoleCard();
        Label playersLabel = new Label("Игроки");
        playersLabel.getStyleClass().add("emphasis");
        for (Player player : players) {
            String name = player.getName() + (player.getId() == selfId ? " (вы)" : "");
            Button button = new Button(name);
            button.setUserData(player.getId());
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add("player");
            button.setOnAction(e -> selectTarget(player.getId()));
            playerButtons.getChildren().add(button);
        }
        VBox rightBox = new VBox(9, roleCard.getCanvas(), playersLabel, playerButtons);
        rightBox.setAlignment(Pos.CENTER);
        rightBox.setPrefWidth(244);
        rightBox.setMaxWidth(244);
        rightBox.getStyleClass().add("sidebar");
        root.setRight(rightBox);
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setMinSize(120, 80);
        messageInput = new TextField();
        messageInput.setPromptText("Введите сообщение...");
        sendButton = new Button("Отправить");
        sendButton.setOnAction(e -> sendMessage());
        messageInput.setOnAction(e -> sendButton.fire());
        phaseLabel = new Label("Этап: ожидание");
        timerLabel = new Label("Осталось: -");
        timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> tick())
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        HBox statusBox = new HBox(15, phaseLabel, timerLabel);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        phaseLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(phaseLabel, Priority.ALWAYS);
        guessInput = new TextField();
        guessInput.setPromptText("Название локации");
        guessButton = new Button("Угадать локацию");
        guessButton.setOnAction(e -> sendGuess());
        guessInput.setOnAction(e -> guessButton.fire());
        guessBox = new HBox(10, guessInput, guessButton);
        guessBox.managedProperty().bind(guessBox.visibleProperty());
        HBox.setHgrow(guessInput, Priority.ALWAYS);
        HBox.setHgrow(messageInput, Priority.ALWAYS);
        HBox inputBox = new HBox(10, messageInput, sendButton);
        VBox chatBox = new VBox(12, statusBox, targetLabel, chatArea, inputBox, guessBox);
        VBox.setVgrow(chatArea, Priority.ALWAYS);
        chatBox.setPadding(new Insets(22));
        root.setCenter(chatBox);
        chatArea.getStyleClass().add("form-control");
        messageInput.getStyleClass().add("form-control");
        guessInput.getStyleClass().add("form-control");
        sendButton.getStyleClass().addAll("btn", "btn-primary");
        guessButton.getStyleClass().addAll("btn", "btn-success");
        phaseLabel.getStyleClass().add("h1");
        timerLabel.getStyleClass().add("countdown");
        updateControls();
    }

    public void onMessage(Message message) {
        if ("ERROR".equals(message.getType())) {
            guessButton.setDisable(false);
            updateControls();
        } else if ("ROLE".equals(message.getType())) {
            isSpy = "SPY".equals(message.getRole());
            roleCard.setRole(message.getRole(), message.getLocation());
        } else if ("PHASE".equals(message.getType())) {
            gameId = message.getGameId();
            step = message.getStep();
            phase = message.getPhase();
            activeId = message.getActiveId();
            targetIds = message.getTargetIds();
            selectedTargetId = null;
            phaseLabel.setText(switch (phase) {
                case "ASK" -> "Вопрос";
                case "ANSWER" -> "Ответ";
                case "DISCUSS" -> "Обсуждение";
                default -> phase;
            });
            messageInput.clear();
            startTimer(message.getSeconds());
            updateControls();
        } else if ("QUESTION".equals(message.getType())) {
            String from = getPlayerName(message.getFromId());
            String target = getPlayerName(message.getTargetId());
            chatArea.appendText(from + " → " + target + ": " + message.getText() + "\n");
        } else if ("ANSWER".equals(message.getType())) {
            String from = getPlayerName(message.getFromId());
            chatArea.appendText(from + " (ответ): " + message.getText() + "\n");
        } else if ("CHAT".equals(message.getType())) {
            String from = getPlayerName(message.getFromId());
            chatArea.appendText(from + ": " + message.getText() + "\n");
        }
    }

    private void updateControls() {
        guessBox.setVisible(isSpy && "DISCUSS".equals(phase));
        boolean myTurn = activeId != null && selfId == activeId;
        boolean canSend = "DISCUSS".equals(phase) || (myTurn && ("ASK".equals(phase) || "ANSWER".equals(phase)));
        playerButtons.setDisable(false);
        messageInput.setDisable(!canSend);
        boolean canAsk = myTurn && "ASK".equals(phase);
        for (var button : playerButtons.getChildren()) {
            int id = (int) button.getUserData();
            button.setDisable(!canAsk || !targetIds.contains(id));
            button.getStyleClass().remove("chosen");
            if (selectedTargetId != null && id == selectedTargetId) {
                button.getStyleClass().add("chosen");
            }
        }
        if ("DISCUSS".equals(phase)) {
            targetLabel.setText(isSpy ? "У вас одна попытка угадать место" : "Обсудите, кто из игроков шпион");
        } else if (activeId == null) {
            targetLabel.setText("Ждём начала хода");
        } else if (!myTurn) {
            targetLabel.setText("Сейчас ходит " + getPlayerName(activeId));
        } else if (!canAsk) {
            targetLabel.setText("Ваш ход. Ответьте на вопрос");
        } else if (selectedTargetId == null) {
            targetLabel.setText("Ваш ход. Выберите игрока справа");
        } else {
            targetLabel.setText("Адресат вопроса — " + getPlayerName(selectedTargetId));
        }
        sendButton.setDisable(!canSend || (canAsk && selectedTargetId == null));
    }

    private void updateTimerLabel() {
        timerLabel.setText("Осталось: " + secondsRemaining + " с");
    }

    private void tick() {
        secondsRemaining--;
        updateTimerLabel();
        if (secondsRemaining <= 0) {
            timer.stop();
        }
    }

    private void startTimer(int seconds) {
        timer.stop();
        secondsRemaining = seconds;
        updateTimerLabel();
        if (secondsRemaining > 0) {
            timer.play();
        }
    }

    private String getPlayerName(int id) {
        for (Player player : players) {
            if (player.getId() == id) {
                return player.getName();
            }
        }
        return "Игрок " + id;
    }

    private void selectTarget(int id) {
        if (!"ASK".equals(phase) || activeId == null || selfId != activeId || !targetIds.contains(id)) {
            return;
        }
        selectedTargetId = id;
        updateControls();
        messageInput.requestFocus();
    }

    private void sendMessage() {
        String text = messageInput.getText();
        if (text.isBlank()) {
            return;
        }
        Message message;
        if ("ASK".equals(phase)) {
            if (selectedTargetId == null) {
                return;
            }
            message = new Message("QUESTION");
            message.setTargetId(selectedTargetId);
        } else if ("ANSWER".equals(phase)) {
            message = new Message("ANSWER");
        } else if ("DISCUSS".equals(phase)) {
            message = new Message("CHAT");
        } else {
            return;
        }
        message.setGameId(gameId);
        message.setStep(step);
        message.setText(text);
        if (!"DISCUSS".equals(phase)) {
            sendButton.setDisable(true);
            messageInput.setDisable(true);
            playerButtons.setDisable(true);
        }
        send.accept(message);
        messageInput.clear();
    }

    private void sendGuess() {
        if (!isSpy || !"DISCUSS".equals(phase) || guessButton.isDisabled()) {
            return;
        }
        String location = guessInput.getText().trim();
        if (location.isBlank()) {
            return;
        }
        Message message = new Message("GUESS");
        message.setGameId(gameId);
        message.setStep(step);
        message.setLocation(location);
        guessButton.setDisable(true);
        send.accept(message);
        guessInput.clear();
    }

    public void dispose() {
        timer.stop();
        roleCard.clear();
        chatArea.clear();
        messageInput.clear();
        guessInput.clear();
        isSpy = false;
        phase = null;
        activeId = null;
        selectedTargetId = null;
        updateControls();
    }
}
