package ru.itis.spy.client.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import lombok.Getter;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;

import java.util.List;
import java.util.function.Consumer;

public class VoteView {

    @Getter
    private final VBox root;

    private final VBox candidates = new VBox(5);

    private final Label timerLabel = new Label();
    private final Label countLabel = new Label("Проголосовали: 0");
    private final Label choiceLabel = new Label("Выберите подозреваемого");

    private final Button voteButton = new Button("Подтвердить голос");

    private final Timeline timer;

    private final int gameId;
    private final int step;
    private final Consumer<Message> send;

    private int seconds;
    private Integer selectedId;
    private boolean voted;

    public VoteView(int selfId, List<Player> players, Message phase, Consumer<Message> send) {
        this.send = send;
        gameId = phase.getGameId();
        step = phase.getStep();
        seconds = phase.getSeconds();

        root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("sheet");
        root.setMaxWidth(490);
        root.setMaxHeight(VBox.USE_PREF_SIZE);
        timerLabel.getStyleClass().add("countdown");

        candidates.setAlignment(Pos.CENTER);

        Label title = new Label("Голосование");
        title.getStyleClass().add("h1");

        for (Player player : players) {
            if (player.getId() == selfId) {
                continue;
            }

            Button button = new Button(player.getName());
            button.getStyleClass().addAll("btn", "candidate");
            button.setMaxWidth(Double.MAX_VALUE);

            button.setOnAction(e -> {
                candidates.getChildren().forEach(node -> node.getStyleClass().remove("chosen"));
                button.getStyleClass().add("chosen");
                selectedId = player.getId();
                choiceLabel.setText("Ваш выбор: " + player.getName());
                voteButton.setDisable(false);
            });

            candidates.getChildren().add(button);
        }

        voteButton.setMaxWidth(Double.MAX_VALUE);
        voteButton.getStyleClass().addAll("btn", "btn-success");
        voteButton.setDisable(true);

        voteButton.setOnAction(e -> sendVote());

        updateTimerLabel();

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));

        timer.setCycleCount(Timeline.INDEFINITE);

        if (seconds > 0) {
            timer.play();
        } else {
            candidates.setDisable(true);
        }

        root.getChildren().addAll(
                title,
                timerLabel,
                countLabel,
                candidates,
                choiceLabel,
                voteButton
        );
    }

    private void sendVote() {
        if (selectedId == null || voted || seconds <= 0 || voteButton.isDisabled()) {
            return;
        }

        Message vote = new Message("VOTE");

        vote.setGameId(gameId);
        vote.setStep(step);
        vote.setTargetId(selectedId);

        candidates.setDisable(true);
        voteButton.setDisable(true);

        send.accept(vote);
    }

    public void onMessage(Message message) {
        if ("ERROR".equals(message.getType())) {
            choiceLabel.setText(message.getText());

            if (!voted && seconds > 0) {
                candidates.setDisable(false);
                voteButton.setDisable(selectedId == null);
            }
            return;
        }

        if (!"VOTE_STATUS".equals(message.getType())) {
            return;
        }

        if (message.getGameId() == null || message.getGameId() != gameId ||
                message.getStep() == null || message.getStep() != step) {
            return;
        }

        countLabel.setText("Проголосовали: " + message.getCount());

        if (Boolean.TRUE.equals(message.getHasVoted())) {
            voted = true;

            candidates.setDisable(true);
            voteButton.setDisable(true);

            choiceLabel.setText("Ваш голос принят");
        }
    }

    private void updateTimerLabel() {
        timerLabel.setText("Осталось: " + seconds + " с");
    }

    private void tick() {
        seconds--;
        updateTimerLabel();

        if (seconds <= 0) {
            timer.stop();
            candidates.setDisable(true);
            voteButton.setDisable(true);
        }
    }

    public void dispose() {
        timer.stop();
    }
}
