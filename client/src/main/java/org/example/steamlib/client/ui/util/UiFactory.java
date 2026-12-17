package org.example.steamlib.client.ui.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.steamlib.common.dto.LibraryStatus;

public final class UiFactory {

    private UiFactory() {}

    public static StackPane createCover(String url, double w, double h, double radius) {
        StackPane box = new StackPane();
        box.setPrefSize(w, h);
        box.setMinSize(w, h);
        box.setMaxSize(w, h);

        Rectangle bg = new Rectangle(w, h, Color.web("#252936"));
        if (radius > 0) {
            bg.setArcWidth(radius);
            bg.setArcHeight(radius);
        }
        box.getChildren().add(bg);

        if (url != null && !url.isBlank()) {
            ImageView iv = new ImageView(new Image(url, w, h, false, true, true));
            if (radius > 0) {
                Rectangle clip = new Rectangle(w, h);
                clip.setArcWidth(radius);
                clip.setArcHeight(radius);
                iv.setClip(clip);
            }
            box.getChildren().add(iv);
        }
        return box;
    }

    public static String formatStatus(LibraryStatus status) {
        if (status == null) return "В библиотеке";
        return switch (status) {
            case PLAYING -> "Играю";
            case COMPLETED -> "Пройдено";
            case BACKLOG -> "В планах";
            case DROPPED -> "Брошено";
        };
    }

    public static String getStatusBadgeStyle(LibraryStatus status) {
        String color = (status == null) ? "#ffffff" : switch (status) {
            case PLAYING -> "#38bdf8";
            case COMPLETED -> "#4ade80";
            case BACKLOG -> "#facc15";
            case DROPPED -> "#f87171";
        };
        return "-fx-background-color: rgba(18, 19, 24, 0.88); -fx-text-fill: " + color
                + "; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 4 10; -fx-background-radius: 6;";
    }
}
