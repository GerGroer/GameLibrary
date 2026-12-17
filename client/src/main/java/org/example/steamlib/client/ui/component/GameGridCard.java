package org.example.steamlib.client.ui.component;

import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.client.ui.util.UiFactory;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class GameGridCard extends VBox {

    private static final String BASE_STYLE =
            "-fx-background-color: #181a20; -fx-background-radius: 14; -fx-border-color: #242731; -fx-border-radius: 14; -fx-cursor: hand;";
    private static final String HOVER_STYLE =
            "-fx-background-color: #1f222b; -fx-background-radius: 14; -fx-border-color: #66c0f4; -fx-border-radius: 14; -fx-cursor: hand;";

    public GameGridCard(GameItem item, Consumer<GameItem> onOpenFull, BiConsumer<Node, GameItem> onOpenQuick) {
        super(10);
        this.setPrefWidth(205);
        this.setPadding(new Insets(10));
        this.setStyle(BASE_STYLE);
        this.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.45)));

        StackPane coverViewport = new StackPane();
        coverViewport.setPrefSize(185, 240);
        coverViewport.setMinSize(185, 240);
        coverViewport.setMaxSize(185, 240);

        Rectangle viewportClip = new Rectangle(185, 240);
        viewportClip.setArcWidth(12);
        viewportClip.setArcHeight(12);
        coverViewport.setClip(viewportClip);

        String coverUrl = item.game() != null ? item.game().coverUrl() : null;
        StackPane coverImageLayer = UiFactory.createCover(coverUrl, 185, 240, 0);

        Region bottomGradient = new Region();
        bottomGradient.setStyle("-fx-background-color: linear-gradient(to top, rgba(18,19,24,0.85) 0%, transparent 55%);");

        Label statusBadge = new Label(UiFactory.formatStatus(item.entry().status()));
        statusBadge.setStyle(UiFactory.getStatusBadgeStyle(item.entry().status()));
        StackPane.setAlignment(statusBadge, Pos.TOP_LEFT);
        StackPane.setMargin(statusBadge, new Insets(8));

        coverViewport.getChildren().addAll(coverImageLayer, bottomGradient, statusBadge);

        Label title = new Label(item.title());
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px;");
        title.setMaxWidth(185);

        HBox genresRow = new HBox(6);
        genresRow.setAlignment(Pos.CENTER_LEFT);
        List<String> genres = (item.game() != null && item.game().genres() != null) ? item.game().genres() : List.of();
        if (genres.isEmpty()) {
            Label emptyGenre = new Label("Игра");
            emptyGenre.getStyleClass().add("genre-chip");
            genresRow.getChildren().add(emptyGenre);
        } else {
            genres.stream().limit(2).forEach(g -> {
                Label chip = new Label(g);
                chip.getStyleClass().add("genre-chip");
                genresRow.getChildren().add(chip);
            });
        }

        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);

        String ratingStr = item.entry().rating() != null ? "★ " + item.entry().rating() + "/5" : "Нет оценки";
        Label ratingLbl = new Label(ratingStr);
        ratingLbl.setStyle("-fx-text-fill: " + (item.entry().rating() != null ? "#facc15" : "#6b7280") + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button quickBtn = new Button("•••");
        quickBtn.setStyle("-fx-background-color: #2b2f3a; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 3 8; -fx-cursor: hand;");
        quickBtn.setOnAction(e -> {
            e.consume();
            onOpenQuick.accept(quickBtn, item);
        });

        footer.getChildren().addAll(ratingLbl, sp, quickBtn);
        this.getChildren().addAll(coverViewport, title, genresRow, footer);

        setupHoverAnimation(coverImageLayer);
        this.setOnMouseClicked(e -> onOpenFull.accept(item));
    }

    private void setupHoverAnimation(Node zoomTarget) {
        Duration dur = Duration.millis(180);

        TranslateTransition liftUp = new TranslateTransition(dur, this);
        liftUp.setToY(-4);
        ScaleTransition zoomIn = new ScaleTransition(dur, zoomTarget);
        zoomIn.setToX(1.06);
        zoomIn.setToY(1.06);
        ParallelTransition enterAnim = new ParallelTransition(liftUp, zoomIn);

        TranslateTransition dropDown = new TranslateTransition(dur, this);
        dropDown.setToY(0);
        ScaleTransition zoomOut = new ScaleTransition(dur, zoomTarget);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);
        ParallelTransition exitAnim = new ParallelTransition(dropDown, zoomOut);

        this.setOnMouseEntered(e -> {
            this.setStyle(HOVER_STYLE);
            exitAnim.stop();
            enterAnim.playFromStart();
        });

        this.setOnMouseExited(e -> {
            this.setStyle(BASE_STYLE);
            enterAnim.stop();
            exitAnim.playFromStart();
        });
    }
}
