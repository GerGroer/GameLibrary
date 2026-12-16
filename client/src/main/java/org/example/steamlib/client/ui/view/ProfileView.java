package org.example.steamlib.client.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.steamlib.client.ui.component.ActivityRowCard;
import org.example.steamlib.client.ui.component.FullGameDialog;
import org.example.steamlib.client.ui.component.LogoutConfirmDialog;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.common.dto.LibraryStatus;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class ProfileView extends ScrollPane {

    private final VBox gamesList = new VBox(14);
    private final List<GameItem> allGames;
    private final Stage ownerStage;
    private final Consumer<GameItem> onGameUpdated;
    private LibraryStatus selectedStatus = null;
    private String sortMode = "По умолчанию";

    public ProfileView(Stage ownerStage, String steamId, List<GameItem> games, Consumer<GameItem> onGameUpdated, Runnable onLogout) {
        this.ownerStage = ownerStage;
        this.allGames = games;
        this.onGameUpdated = onGameUpdated;
        this.setFitToWidth(true);

        VBox container = new VBox(24);
        container.setPadding(new Insets(28, 48, 48, 48));

        HBox profileHeader = createProfileHero(steamId, onLogout);

        HBox controlsRow = new HBox(12);
        controlsRow.setAlignment(Pos.CENTER_LEFT);

        Label listHeader = new Label("Игры в библиотеке");
        listHeader.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(
                "По умолчанию",
                "По названию (А–Я)",
                "По названию (Я–А)",
                "По оценке (высокая → низкая)",
                "По статусу"
        );
        sortBox.setValue("По умолчанию");
        sortBox.getStyleClass().add("dark-combo");
        sortBox.setOnAction(e -> {
            sortMode = sortBox.getValue();
            renderList();
        });

        controlsRow.getChildren().addAll(listHeader, spacer, sortBox);

        HBox statusPills = createStatusFilterBar();
        renderList();

        container.getChildren().addAll(profileHeader, controlsRow, statusPills, gamesList);
        this.setContent(container);
    }

    private HBox createProfileHero(String steamId, Runnable onLogout) {
        HBox profileHeader = new HBox(24);
        profileHeader.setPadding(new Insets(28));
        profileHeader.setAlignment(Pos.CENTER_LEFT);
        profileHeader.setStyle("-fx-background-color: linear-gradient(to right, #1b1e28, #281d2d); -fx-background-radius: 16; -fx-border-color: #2e3240; -fx-border-radius: 16;");

        StackPane avatar = new StackPane();
        Circle circle = new Circle(42, Color.web("#ff4655"));
        Label initials = new Label("S");
        initials.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");
        avatar.getChildren().addAll(circle, initials);

        VBox userInfo = new VBox(8);
        HBox titleRow = new HBox(12);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label profileTitle = new Label("Профиль Steam");
        profileTitle.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");

        long completedCount = allGames.stream()
                .filter(g -> g.entry().status() == LibraryStatus.COMPLETED)
                .count();

        Label statsBadge = new Label("Пройдено: " + completedCount + " из " + allGames.size());
        statsBadge.setStyle("-fx-background-color: #ff4655; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 4 12; -fx-background-radius: 8;");

        titleRow.getChildren().addAll(profileTitle, statsBadge);

        Label steamIdLabel = new Label("SteamID: " + steamId + "  •  Всего в коллекции: " + allGames.size());
        steamIdLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");

        userInfo.getChildren().addAll(titleRow, steamIdLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Выйти из аккаунта");
        logoutBtn.setStyle("-fx-background-color: #2b2f3a; -fx-text-fill: #f87171; -fx-font-weight: bold; -fx-padding: 10 18; -fx-background-radius: 10; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> LogoutConfirmDialog.show(ownerStage, steamId, onLogout));

        profileHeader.getChildren().addAll(avatar, userInfo, spacer, logoutBtn);
        return profileHeader;
    }

    private HBox createStatusFilterBar() {
        HBox bar = new HBox(10);
        Button allBtn = createPill("Все", null, bar);
        allBtn.getStyleClass().setAll("filter-pill-active");

        bar.getChildren().addAll(
                allBtn,
                createPill("Играю", LibraryStatus.PLAYING, bar),
                createPill("Пройдено", LibraryStatus.COMPLETED, bar),
                createPill("В планах", LibraryStatus.BACKLOG, bar),
                createPill("Брошено", LibraryStatus.DROPPED, bar)
        );
        return bar;
    }

    private Button createPill(String text, LibraryStatus status, HBox bar) {
        Button btn = new Button(text);
        btn.getStyleClass().add("filter-pill");
        btn.setOnAction(e -> {
            selectedStatus = status;
            bar.getChildren().forEach(n -> n.getStyleClass().setAll("filter-pill"));
            btn.getStyleClass().setAll("filter-pill-active");
            renderList();
        });
        return btn;
    }

    private void renderList() {
        gamesList.getChildren().clear();

        List<GameItem> filtered = allGames.stream()
                .filter(g -> selectedStatus == null || g.entry().status() == selectedStatus)
                .sorted(getComparator())
                .toList();

        if (filtered.isEmpty()) {
            Label empty = new Label("Игр с выбранным статусом пока нет");
            empty.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 14px; -fx-padding: 20 0;");
            gamesList.getChildren().add(empty);
            return;
        }

        for (GameItem item : filtered) {
            gamesList.getChildren().add(new ActivityRowCard(item, selected ->
                    FullGameDialog.show(ownerStage, selected, updated -> {
                        onGameUpdated.accept(updated);
                        renderList();
                    })
            ));
        }
    }

    private Comparator<GameItem> getComparator() {
        return switch (sortMode) {
            case "По названию (А–Я)" -> Comparator.comparing(GameItem::title, String.CASE_INSENSITIVE_ORDER);
            case "По названию (Я–А)" -> Comparator.comparing(GameItem::title, String.CASE_INSENSITIVE_ORDER).reversed();
            case "По оценке (высокая → низкая)" -> Comparator.comparing(
                    (GameItem g) -> g.entry().rating() != null ? g.entry().rating() : -1
            ).reversed();
            case "По статусу" -> Comparator.comparing(
                    g -> g.entry().status() != null ? g.entry().status().ordinal() : 99
            );
            default -> (a, b) -> 0;
        };
    }
}
