package ru.itis.spy.client.table;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.Cursor;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Duration;
import lombok.Getter;

public class RoleCard {
    @Getter
    private Canvas canvas;
    private String role;
    private String location;
    private boolean opened;
    private Timeline animation;
    private boolean animating;
    private int frame;

    public RoleCard() {
        canvas = new Canvas(200, 300);
        canvas.setCursor(Cursor.HAND);
        draw();
        canvas.setOnMousePressed(e -> {
            if (role == null || animating) {
                return;
            }
            flip();
        });
    }

    public void setRole(String role, String location) {
        this.role = role;
        this.location = location;
        opened = false;
        draw();
    }

    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        Color ink = Color.web("#142937");
        Color gold = Color.web("#f5bf60");
        gc.setFill(opened ? Color.web("#fff3d4") : ink);
        gc.fillRoundRect(0, 0, 200, 300, 20, 20);
        gc.setStroke(opened ? ink : gold);
        gc.setFill(opened ? ink : gold);
        gc.setLineWidth(1);
        gc.strokeRoundRect(8, 8, 184, 284, 14, 14);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.BOLD, 13));

        if (!opened) {
            gc.fillText("С Е К Р Е Т Н О", 100, 80);
            gc.setLineWidth(2);
            gc.beginPath();
            gc.lineTo(50, 115);
            gc.lineTo(150, 115);
            gc.lineTo(150, 180);
            gc.lineTo(50, 180);
            gc.lineTo(50, 115);
            gc.lineTo(100, 153);
            gc.lineTo(150, 115);
            gc.stroke();
            gc.fillOval(93, 146, 14, 14);
            gc.setFill(Color.WHITE);
            gc.fillText("Открыть карту", 100, 225);
            return;
        }
        gc.fillText("Л И Ч Н О Е   Д Е Л О", 100, 47);
        gc.fillText("Скрыть карту", 100, 266);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("System", 12));
        gc.fillText("Р О Л Ь", 20, 101);
        gc.fillText("Л О К А Ц И Я", 20, 169);
        gc.beginPath();
        gc.lineTo(20, 65);
        gc.lineTo(180, 65);
        gc.stroke();
        gc.setFont(Font.font("System", FontWeight.BOLD, 16));
        if ("SPY".equals(role)) {
            gc.fillText("Шпион", 20, 123);
            gc.fillText("Угадайте по ответам", 20, 191);
        } else if ("CIVILIAN".equals(role)) {
            gc.fillText("Мирный житель", 20, 123);
            gc.fillText(location, 20, 191, 160);
        }
        gc.beginPath();
        gc.lineTo(20, 234);
        gc.lineTo(180, 234);
        gc.stroke();
    }

    private void flip() {
        animating = true;
        frame = 0;
        animation = new Timeline(new KeyFrame(Duration.millis(15),
                new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent actionEvent) {
                        frame++;
                        if (frame <= 10) {
                            canvas.setScaleX(1.0 - frame / 10.0);
                        }
                        if (frame == 10) {
                            opened = !opened;
                            draw();
                        }
                        if (frame > 10) {
                            canvas.setScaleX((frame - 10) / 10.0);
                        }
                        if (frame == 20) {
                            animating = false;
                        }
                    }
                }));

        animation.setCycleCount(20);
        animation.play();
    }

    private void stopAnimation() {
        if (animation != null) {
            animation.stop();
        }
        animating = false;
        frame = 0;
        canvas.setScaleX(1.0);
    }

    public void clear() {
        stopAnimation();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        role = null;
        location = null;
        opened = false;

    }
}
