package ru.itis.spy.client.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

class SpyBadge extends Canvas {
    SpyBadge() {
        super(240, 240);
        GraphicsContext gc = getGraphicsContext2D();
        Color ink = Color.web("#142937");
        Color light = Color.web("#fff3d4");
        gc.setFill(Color.web("#f5bf60"));
        gc.fillOval(9, 9, 222, 222);
        gc.setStroke(Color.web("#f5bf60"));
        gc.strokeOval(2, 2, 236, 236);

        gc.setFill(ink);
        gc.fillOval(68, 51, 104, 127);
        gc.fillPolygon(new double[]{20, 84, 55, 120, 185, 156, 220, 220, 20},
                new double[]{213, 171, 130, 162, 130, 171, 213, 240, 240}, 9);
        gc.setFill(light);
        gc.fillPolygon(new double[]{80, 120, 160, 120}, new double[]{159, 180, 159, 221}, 4);
        gc.setFill(ink);
        gc.fillPolygon(new double[]{108, 132, 125, 134, 106, 115},
                new double[]{180, 180, 191, 226, 226, 191}, 6);

        gc.setFill(light);
        gc.fillRoundRect(67, 98, 106, 39, 36, 36);
        gc.setFill(ink);
        gc.fillRoundRect(74, 106, 42, 24, 21, 21);
        gc.fillRoundRect(124, 106, 42, 24, 21, 21);
        gc.fillRect(112, 111, 16, 5);
        gc.fillPolygon(new double[]{54, 74, 120, 166, 186}, new double[]{91, 32, 45, 32, 91}, 5);
        gc.setFill(Color.web("#23ad96"));
        gc.fillRect(61, 75, 118, 12);
        gc.setFill(ink);
        gc.fillRoundRect(21, 86, 198, 16, 16, 16);
    }
}
