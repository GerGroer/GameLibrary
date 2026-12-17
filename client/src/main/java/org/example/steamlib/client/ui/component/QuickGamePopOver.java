package org.example.steamlib.client.ui.component;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;

import java.util.function.Consumer;

public final class QuickGamePopOver {

    private QuickGamePopOver() {}

    public static void show(Node owner, GameItem item, Consumer<GameItem> onItemUpdated) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: #1e212b; -fx-background-radius: 10;");

        Label title = new Label(item.title());
        title.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

        String ratingText = item.entry().rating() != null ? "Личная оценка: ★ " + item.entry().rating() + " / 5" : "Личная оценка: не задана";
        Label rating = new Label(ratingText);
        rating.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13px;");

        Label statusLbl = new Label("Статус прохождения:");
        statusLbl.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");

        ComboBox<LibraryStatus> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(LibraryStatus.values());
        statusBox.setValue(item.entry().status());

        statusBox.setOnAction(e -> {
            LibraryStatus newStatus = statusBox.getValue();
            if (newStatus != null && newStatus != item.entry().status()) {
                // Сохранение на сервер выполняет обработчик onItemUpdated (App#onGameUpdated)
                LibraryEntryDto updatedEntry = new LibraryEntryDto(
                        item.entry().gameId(),
                        item.entry().gameTitle(),
                        newStatus,
                        item.entry().rating(),
                        item.entry().notes()
                );
                onItemUpdated.accept(new GameItem(item.game(), updatedEntry));
            }
        });

        box.getChildren().addAll(title, rating, statusLbl, statusBox);

        PopOver popOver = new PopOver(box);
        popOver.setDetachable(false);
        popOver.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
        popOver.show(owner);
    }
}

