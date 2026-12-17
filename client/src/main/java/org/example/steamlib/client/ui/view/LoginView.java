package org.example.steamlib.client.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Экран входа: адрес сервера + SteamID. Сам ничего не делает с сетью — передаёт данные обработчику. */
public class LoginView extends StackPane {

    /** Что делать, когда пользователь нажал «Войти» / «Импортировать». */
    public interface Handler {
        void connect(String host, int port, String steamId, boolean importLibrary);
    }

    private final TextField serverField = new TextField("localhost:5555");
    private final TextField steamIdField = new TextField();
    private final Label statusLabel = new Label();
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Button loginBtn = new Button("Войти");
    private final Button importBtn = new Button("Войти и импортировать библиотеку из Steam");
    private final Button demoBtn = new Button("Демо-режим (без сервера)");

    public LoginView(Handler handler, Runnable onDemo) {
        VBox card = new VBox(14);
        card.setMaxWidth(460);
        card.setPadding(new Insets(32));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #1b2838; -fx-background-radius: 14; "
                + "-fx-border-color: #2a475e; -fx-border-radius: 14;");

        Label logo = new Label("STEAM LIBRARY");
        logo.getStyleClass().add("logo-text");

        Label hint = new Label("Введите SteamID64 (17 цифр). Профиль Steam должен быть публичным, "
                + "если вы импортируете библиотеку.");
        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: #8f98a0; -fx-font-size: 13px;");

        Label serverLabel = new Label("Сервер (адрес:порт)");
        serverLabel.setStyle("-fx-text-fill: #c7d5e0;");
        serverField.getStyleClass().add("dark-input");

        Label idLabel = new Label("SteamID64");
        idLabel.setStyle("-fx-text-fill: #c7d5e0;");
        steamIdField.getStyleClass().add("dark-input");
        steamIdField.setPromptText("76561198000000000");

        statusLabel.setWrapText(true);
        progress.setMaxSize(28, 28);
        progress.setVisible(false);

        loginBtn.getStyleClass().add("btn-accent");
        importBtn.getStyleClass().add("btn-accent");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        importBtn.setMaxWidth(Double.MAX_VALUE);
        demoBtn.setMaxWidth(Double.MAX_VALUE);
        demoBtn.setStyle("-fx-background-color: #2a475e; -fx-text-fill: #c7d5e0; -fx-background-radius: 10; -fx-cursor: hand;");

        loginBtn.setOnAction(e -> submit(handler, false));
        importBtn.setOnAction(e -> submit(handler, true));
        steamIdField.setOnAction(e -> submit(handler, false));
        demoBtn.setOnAction(e -> onDemo.run());

        card.getChildren().addAll(logo, hint, serverLabel, serverField, idLabel, steamIdField,
                loginBtn, importBtn, progress, statusLabel, demoBtn);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(24));
        getChildren().add(card);
    }

    private void submit(Handler handler, boolean importLibrary) {
        String steamId = steamIdField.getText().trim();
        if (!steamId.matches("\\d{17}")) {
            showError("SteamID должен состоять из 17 цифр");
            return;
        }

        String serverText = serverField.getText().trim();
        int colon = serverText.lastIndexOf(':');
        String host = colon > 0 ? serverText.substring(0, colon) : serverText;
        int port;
        try {
            port = colon > 0 ? Integer.parseInt(serverText.substring(colon + 1).trim()) : 5555;
        } catch (NumberFormatException ex) {
            showError("Порт сервера должен быть числом");
            return;
        }
        if (host.isBlank()) {
            showError("Укажите адрес сервера");
            return;
        }
        handler.connect(host, port, steamId, importLibrary);
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px;");
        statusLabel.setText(message);
    }

    /** Блокирует кнопки на время запроса и показывает пояснение. */
    public void setBusy(boolean busy, String message) {
        progress.setVisible(busy);
        loginBtn.setDisable(busy);
        importBtn.setDisable(busy);
        demoBtn.setDisable(busy);
        serverField.setDisable(busy);
        steamIdField.setDisable(busy);
        if (busy) {
            statusLabel.setStyle("-fx-text-fill: #66c0f4; -fx-font-size: 13px;");
            statusLabel.setText(message == null ? "" : message);
        } else if (message != null) {
            statusLabel.setText(message);
        }
    }
}
