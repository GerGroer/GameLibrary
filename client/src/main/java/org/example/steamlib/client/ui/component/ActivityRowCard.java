package org.example.steamlib.client.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.client.ui.util.UiFactory;

import java.util.function.Consumer;

public class ActivityRowCard extends HBox {

    public ActivityRowCard(GameItem item, Consumer<GameItem> onOpenDetails) {
        super(18);
        this.setPadding(new Insets(14));
        this.setAlignment(Pos.CENTER_LEFT);
        this.setStyle("-fx-background-color: #181a20; -fx-background-radius: 12; -fx-border-color: #242731; -fx-border-radius: 12; -fx-cursor: hand;");

        String coverUrl = item.game() != null ? item.game().coverUrl() : null;
        StackPane coverBox = UiFactory.createCover(coverUrl, 160, 74, 8);

        VBox centerInfo = new VBox(6);
        HBox.setHgrow(centerInfo, Priority.ALWAYS);

        Label title = new Label(item.title());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        String descText = (item.game() != null && item.game().description() != null && !item.game().description().isBlank())
                ? item.game().description()
                : (item.entry().notes() != null ? item.entry().notes() : "Описание отсутствует");
        Label shortDesc = new Label(descText);
        shortDesc.setStyle("-fx-text-fill: #8a90a2; -fx-font-size: 13px;");
        shortDesc.setMaxWidth(640);

        centerInfo.getChildren().addAll(title, shortDesc);

        VBox rightStats = new VBox(6);
        rightStats.setAlignment(Pos.CENTER_RIGHT);

        Label statusBadge = new Label(UiFactory.formatStatus(item.entry().status()));
        statusBadge.setStyle(UiFactory.getStatusBadgeStyle(item.entry().status()));

        String ratingText = item.entry().rating() != null ? "★ Оценка: " + item.entry().rating() + " / 5" : "Без оценки";
        Label ratingLabel = new Label(ratingText);
        ratingLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");

        rightStats.getChildren().addAll(statusBadge, ratingLabel);
        this.getChildren().addAll(coverBox, centerInfo, rightStats);

        this.setOnMouseEntered(e -> this.setStyle("-fx-background-color: #20232c; -fx-background-radius: 12; -fx-border-color: #66c0f4; -fx-border-radius: 12; -fx-cursor: hand;"));
        this.setOnMouseExited(e -> this.setStyle("-fx-background-color: #181a20; -fx-background-radius: 12; -fx-border-color: #242731; -fx-border-radius: 12; -fx-cursor: hand;"));
        this.setOnMouseClicked(e -> onOpenDetails.accept(item));
    }
}
