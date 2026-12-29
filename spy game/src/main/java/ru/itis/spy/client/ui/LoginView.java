package ru.itis.spy.client.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lombok.Getter;

@Getter
public class LoginView {
    private final HBox root = new HBox();
    private final TextField addressInput = new TextField("localhost");
    private final TextField portInput = new TextField("5000");
    private final TextField nameInput = new TextField();
    private final TextField codeInput = new TextField();
    private final Button joinButton = new Button("Присоединиться");
    private final Button createButton = new Button("Создать комнату");
    private final Label status = new Label();

    public LoginView() {
        Label title = new Label("ШПИОН");
        title.getStyleClass().add("wordmark");
        Label subtitle = new Label("3–6 игроков   /   1 шпион");
        subtitle.getStyleClass().add("subtitle");
        VBox cover = new VBox(16, new SpyBadge(), title, subtitle);
        cover.setAlignment(Pos.CENTER);
        cover.getStyleClass().add("cover");
        cover.prefWidthProperty().bind(root.widthProperty().multiply(0.42));

        Label heading = new Label("Вход в игру");
        heading.getStyleClass().add("h1");
        VBox address = field("Адрес сервера", addressInput);
        HBox.setHgrow(address, Priority.ALWAYS);
        portInput.setPrefColumnCount(5);
        HBox server = new HBox(12, address, field("Порт", portInput));

        nameInput.setPromptText("Как вас называть?");
        codeInput.setPromptText("4 цифры");
        createButton.getStyleClass().addAll("btn", "btn-success");
        joinButton.getStyleClass().addAll("btn", "btn-primary");
        createButton.setMaxWidth(Double.MAX_VALUE);
        joinButton.setMaxWidth(Double.MAX_VALUE);

        status.setWrapText(true);
        status.setMinHeight(42);
        status.getStyleClass().add("feedback");
        VBox form = new VBox(14, heading, server, field("Имя игрока", nameInput), createButton,
                field("Код существующей комнаты", codeInput), joinButton, status);
        form.setMaxWidth(344);
        VBox panel = new VBox(form);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("login");
        HBox.setHgrow(panel, Priority.ALWAYS);
        root.getChildren().addAll(cover, panel);
    }

    private VBox field(String title, TextField input) {
        Label label = new Label(title);
        label.setLabelFor(input);
        input.getStyleClass().add("form-control");
        return new VBox(5, label, input);
    }

    public boolean validateFields(boolean create) {
        if (addressInput.getText().isBlank()) {
            showError("Введите адрес сервера");
            addressInput.requestFocus();
            return false;
        }
        try {
            int port = Integer.parseInt(portInput.getText().strip());
            if (port < 1 || port > 65535) {
                showError("Порт должен быть от 1 до 65535");
                portInput.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Введите порт целым числом");
            portInput.requestFocus();
            return false;
        }
        if (nameInput.getText().isBlank()) {
            showError("Введите имя игрока");
            nameInput.requestFocus();
            return false;
        }
        if (!create && !codeInput.getText().strip().matches("[1-9][0-9]{3}")) {
            showError("Введите код комнаты от 1000 до 9999");
            codeInput.requestFocus();
            return false;
        }
        return true;
    }

    public void setBusy(boolean busy) {
        root.setDisable(busy);
        status.setText(busy ? "Подключаемся…" : "");
    }

    public void showError(String text) {
        status.setText(text);
    }
}

