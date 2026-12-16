package org.example.steamlib.client.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.steamlib.client.ui.model.GameItem;

import java.util.List;
import java.util.function.Consumer;

public class MainView extends BorderPane {

    public MainView(Stage stage, String steamId, List<GameItem> games, Consumer<GameItem> onGameUpdated, Runnable onLogout) {
        HBox navbar = new HBox(24);
        navbar.setPadding(new Insets(14, 36, 14, 36));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.getStyleClass().add("navbar");

        Label logo = new Label("IGM // STEAM LIB");
        logo.getStyleClass().add("logo-text");

        Button profileTab = new Button("Профиль");
        Button libraryTab = new Button("Библиотека");
        profileTab.getStyleClass().addAll("nav-btn", "nav-btn-active");
        libraryTab.getStyleClass().add("nav-btn");

        profileTab.setOnAction(e -> {
            profileTab.getStyleClass().setAll("nav-btn", "nav-btn-active");
            libraryTab.getStyleClass().setAll("nav-btn");
            this.setCenter(new ProfileView(stage, steamId, games, onGameUpdated, onLogout));
        });

        libraryTab.setOnAction(e -> {
            libraryTab.getStyleClass().setAll("nav-btn", "nav-btn-active");
            profileTab.getStyleClass().setAll("nav-btn");
            this.setCenter(new LibraryView(stage, games, onGameUpdated));
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userPill = new Label("ID: " + steamId);
        userPill.setStyle("-fx-background-color: #23262f; -fx-text-fill: white; -fx-padding: 6 14; -fx-background-radius: 20; -fx-font-weight: bold;");

        navbar.getChildren().addAll(logo, profileTab, libraryTab, spacer, userPill);

        this.setTop(navbar);
        this.setCenter(new ProfileView(stage, steamId, games, onGameUpdated, onLogout));
    }
}
