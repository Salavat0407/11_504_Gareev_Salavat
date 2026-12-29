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

@Getter
public class LobbyView {
    private final VBox root = new VBox(12);
    private final Button readyButton;
    private final Button startButton = new Button("Начать игру");
    private boolean ready;

    public LobbyView(Message state) {
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(510);
        root.setMaxHeight(VBox.USE_PREF_SIZE);
        root.getStyleClass().add("sheet");

        Label title = new Label("Комната " + state.getCode());
        title.getStyleClass().add("h1");
        root.getChildren().add(title);
        if (state.getReason() != null) {
            Label reason = new Label(state.getReason());
            reason.getStyleClass().add("feedback");
            root.getChildren().add(reason);
        }

        int selfId = state.getSelfId();
        int hostId = state.getHostId();
        int count = state.getPlayers().size();
        int readyCount = 0;
        VBox rows = new VBox(4);
        for (Player player : state.getPlayers()) {
            String name = player.getName();
            if (player.getId() == selfId) {
                name += " (вы)";
                ready = player.isReady();
            }
            if (player.getId() == hostId) {
                name += "  ·  создатель";
            }
            if (player.isReady()) {
                readyCount++;
            }

            Label playerName = new Label(name);
            playerName.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(playerName, Priority.ALWAYS);
            Label status = new Label(player.isReady() ? "Готов" : "Не готов");
            status.setMinWidth(Label.USE_PREF_SIZE);
            status.getStyleClass().add(player.isReady() ? "ready" : "muted");
            HBox row = new HBox(10, playerName, status);
            row.getStyleClass().add("row");
            rows.getChildren().add(row);
        }
        Label hint = new Label();
        if (count < 3) {
            hint.setText("Для старта нужно от 3 до 6 игроков");
        } else if (readyCount < count) {
            hint.setText("Готовы " + readyCount + " из " + count + " игроков");
        } else {
            hint.setText(selfId == hostId ? "Все готовы. Можно начинать!" : "Все готовы. Ждём старта");
        }

        readyButton = new Button(ready ? "Отменить готовность" : "Готов");
        readyButton.getStyleClass().addAll("btn", ready ? "candidate" : "btn-success");
        readyButton.setMaxWidth(Double.MAX_VALUE);
        root.getChildren().addAll(hint, rows, readyButton);

        if (selfId == hostId) {
            startButton.getStyleClass().addAll("btn", "btn-primary");
            startButton.setMaxWidth(Double.MAX_VALUE);
            startButton.setDisable(count < 3 || count > 6 || readyCount != count);
            root.getChildren().add(startButton);
        }
    }
}
