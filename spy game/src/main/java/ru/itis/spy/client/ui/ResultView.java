package ru.itis.spy.client.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.Getter;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;
import ru.itis.spy.protocol.VoteCount;

import java.util.List;
import java.util.function.Consumer;

public class ResultView {
    @Getter
    private final VBox root = new VBox(12);
    private final Button back = new Button("В лобби");

    public ResultView(Message result, List<Player> players, Consumer<Message> send) {
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(510);
        root.setMaxHeight(VBox.USE_PREF_SIZE);
        root.getStyleClass().add("sheet");

        Label title = new Label("SPY".equals(result.getWinner()) ? "Победил шпион" : "Победили мирные");
        title.getStyleClass().add("h1");
        root.getChildren().addAll(title, new Label(result.getReason()),
                row("Шпион", nameOf(players, result.getSpyId())),
                row("Локация", result.getLocation()));

        if (result.getVotes().isEmpty()) {
            root.getChildren().add(new Label("Голосования не было"));
        } else {
            Label caption = new Label("Полученные голоса");
            caption.getStyleClass().add("muted");
            VBox votes = new VBox(3);
            for (VoteCount vote : result.getVotes()) {
                votes.getChildren().add(row(nameOf(players, vote.getId()), String.valueOf(vote.getCount())));
            }
            root.getChildren().addAll(caption, votes);
        }

        back.setMaxWidth(Double.MAX_VALUE);
        back.getStyleClass().addAll("btn", "btn-primary");
        back.setOnAction(e -> {
            back.setDisable(true);
            back.setText("Ждём остальных игроков…");
            Message message = new Message("BACK_TO_LOBBY");
            message.setGameId(result.getGameId());
            send.accept(message);
        });
        root.getChildren().add(back);
    }

    private HBox row(String text, String value) {
        Label label = new Label(text);
        label.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(label, Priority.ALWAYS);
        Label detail = new Label(value);
        detail.getStyleClass().add("emphasis");
        HBox row = new HBox(10, label, detail);
        row.getStyleClass().add("row");
        return row;
    }

    private String nameOf(List<Player> players, int id) {
        for (Player player : players) {
            if (player.getId() == id) {
                return player.getName();
            }
        }
        return "Игрок №" + id;
    }

    public void enableReturn() {
        back.setText("В лобби");
        back.setDisable(false);
    }
}
