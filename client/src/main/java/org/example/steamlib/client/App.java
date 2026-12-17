package org.example.steamlib.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.steamlib.client.net.GameServiceProxy;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.client.ui.view.LoginView;
import org.example.steamlib.client.ui.view.MainView;
import org.example.steamlib.common.dto.GameDto;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;
import org.example.steamlib.common.dto.UserDto;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Точка входа JavaFX-клиента.
 * Поток работы: экран входа (SteamID) → подключение к серверу → библиотека пользователя.
 * Изменения статуса и оценки уходят на сервер в фоновом потоке. «Демо-режим» работает без сервера.
 */
public class App extends Application {
    private static final String STYLESHEET = "/org/example/steamlib/client/styles.css";

    /** Результат успешного подключения: соединение, пользователь и его библиотека. */
    private record Session(GameServiceProxy service, UserDto user, List<GameItem> items) {}

    private Stage stage;
    private LoginView loginView;
    private GameServiceProxy service;   // null в демо-режиме
    private UserDto user;
    private final List<GameItem> games = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setMinWidth(560);
        stage.setMinHeight(560);
        showLogin();
        stage.show();
    }

    @Override
    public void stop() {
        closeService();
    }

    // ---------- экраны ----------

    private void showLogin() {
        closeService();
        user = null;
        games.clear();
        loginView = new LoginView(this::connect, this::startDemo);
        show(loginView, "Steam Library — вход", 560, 640);
    }

    private void showMain(String steamId, String title) {
        MainView root = new MainView(stage, steamId, games, this::onGameUpdated, this::showLogin);
        show(root, title, 1280, 800);
        stage.setMinWidth(960);
        stage.setMinHeight(640);
    }

    private void show(Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        URL css = getClass().getResource(STYLESHEET);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setTitle(title);
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    // ---------- подключение к серверу ----------

    private void connect(String host, int port, String steamId, boolean importLibrary) {
        loginView.setBusy(true, importLibrary
                ? "Импорт библиотеки из Steam. Это может занять несколько минут..."
                : "Подключение к серверу...");

        Task<Session> task = new Task<>() {
            @Override
            protected Session call() throws Exception {
                GameServiceProxy proxy = new GameServiceProxy(host, port);
                try {
                    UserDto u = importLibrary ? proxy.importSteamLibrary(steamId) : proxy.ensureUser(steamId);
                    if (u == null) throw new IllegalStateException("Сервер не вернул данные пользователя");
                    List<GameItem> items = proxy.getLibrary(u.id()).stream()
                            .map(entry -> new GameItem(entry.game(), entry))
                            .toList();
                    return new Session(proxy, u, items);
                } catch (RuntimeException e) {
                    proxy.close();
                    throw e;
                }
            }
        };

        task.setOnSucceeded(e -> {
            Session session = task.getValue();
            service = session.service();
            user = session.user();
            games.clear();
            games.addAll(session.items());
            showMain(steamId, "Steam Library — " + user.username());
        });
        task.setOnFailed(e -> {
            loginView.setBusy(false, null);
            loginView.showError(describe(task.getException(), host, port));
        });

        Thread thread = new Thread(task, "connect");
        thread.setDaemon(true);
        thread.start();
    }

    private static String describe(Throwable ex, String host, int port) {
        if (ex instanceof IOException) {
            return "Не удалось подключиться к серверу " + host + ":" + port
                    + ". Проверьте, что сервер запущен.";
        }
        if (ex instanceof UncheckedIOException) {
            return "Связь с сервером потеряна.";
        }
        String message = ex.getMessage();
        return message == null || message.isBlank() ? "Ошибка: " + ex.getClass().getSimpleName() : message;
    }

    // ---------- сохранение изменений ----------

    /** Вызывается диалогами при изменении статуса/оценки: сразу обновляет список, сохраняет в фоне. */
    private void onGameUpdated(GameItem updated) {
        int index = indexOf(updated.gameId());
        if (index < 0) return;
        GameItem old = games.get(index);
        games.set(index, updated);

        if (service == null || user == null) return;   // демо-режим: только локально
        persist(service, user.id(), old, updated);
    }

    private void persist(GameServiceProxy proxy, int userId, GameItem old, GameItem updated) {
        LibraryEntryDto before = old.entry();
        LibraryEntryDto after = updated.entry();

        Thread thread = new Thread(() -> {
            try {
                if (before.status() != after.status() && after.status() != null) {
                    proxy.updateEntryStatus(userId, after.gameId(), after.status());
                }
                // оценку можно только поставить/изменить; снять (null) протокол не умеет
                if (after.rating() != null && !Objects.equals(before.rating(), after.rating())) {
                    proxy.rateGame(userId, after.gameId(), after.rating());
                }
            } catch (RuntimeException ex) {
                Platform.runLater(() -> {
                    int i = indexOf(old.gameId());
                    if (i >= 0) games.set(i, old);
                    Alert alert = new Alert(Alert.AlertType.ERROR,
                            "Не удалось сохранить изменения для «" + old.title() + "»: " + describeRuntime(ex)
                                    + "\nИзменение отменено — откройте раздел заново, чтобы увидеть актуальные данные.");
                    alert.initOwner(stage);
                    alert.showAndWait();
                });
            }
        }, "persist");
        thread.setDaemon(true);
        thread.start();
    }

    private static String describeRuntime(RuntimeException ex) {
        String message = ex.getMessage();
        return message == null || message.isBlank() ? ex.getClass().getSimpleName() : message;
    }

    private int indexOf(int gameId) {
        for (int i = 0; i < games.size(); i++) {
            if (games.get(i).gameId() == gameId) return i;
        }
        return -1;
    }

    // ---------- демо-режим ----------

    private void startDemo() {
        closeService();
        user = null;
        games.clear();
        games.addAll(List.of(
                demoGame(1, "Cyberpunk 2077", List.of("RPG", "Action"), LibraryStatus.PLAYING, 5),
                demoGame(2, "Hollow Knight", List.of("Metroidvania", "Indie"), LibraryStatus.COMPLETED, 5),
                demoGame(3, "Elden Ring", List.of("Souls-like", "RPG"), LibraryStatus.BACKLOG, null),
                demoGame(4, "Hades", List.of("Roguelike", "Action"), LibraryStatus.DROPPED, 4)
        ));
        showMain("демо", "Steam Library — демонстрационный режим");
    }

    private static GameItem demoGame(int id, String title, List<String> genres,
                                     LibraryStatus status, Integer rating) {
        GameDto game = new GameDto(id, title,
                "Демонстрационная запись. Войдите через сервер, чтобы загружать реальные данные.",
                genres, null);
        LibraryEntryDto entry = new LibraryEntryDto(id, title, status, rating, null, game);
        return new GameItem(game, entry);
    }

    private void closeService() {
        if (service != null) {
            try {
                service.close();
            } catch (IOException ignored) {
                // соединение и так закрывается
            }
            service = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
