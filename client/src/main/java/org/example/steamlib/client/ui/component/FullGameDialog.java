package org.example.steamlib.client.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.controlsfx.control.Rating;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.client.ui.util.UiFactory;
import org.example.steamlib.common.dto.LibraryEntryDto;
import org.example.steamlib.common.dto.LibraryStatus;

import java.util.function.Consumer;

public final class FullGameDialog {

    private FullGameDialog() {}

    public static void show(Stage owner, GameItem item, Consumer<GameItem> onItemSaved) {
        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(item.title());

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(28));
        layout.setStyle("-fx-background-color: #121318;");

        HBox topBanner = new HBox(20);
        topBanner.setPadding(new Insets(20));
        topBanner.setStyle("-fx-background-color: #181a20; -fx-background-radius: 14;");

        String coverUrl = item.game() != null ? item.game().coverUrl() : null;
        StackPane poster = UiFactory.createCover(coverUrl, 150, 210, 10);

        VBox infoCol = new VBox(10);
        Label title = new Label(item.title());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");

        String genresStr = (item.game() != null && item.game().genres() != null && !item.game().genres().isEmpty())
                ? String.join(", ", item.game().genres())
                : "Не указаны";
        Label genresLabel = new Label("Жанры: " + genresStr);
        genresLabel.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: bold;");

        String descStr = (item.game() != null && item.game().description() != null)
                ? item.game().description()
                : "Подробное описание отсутствует.";
        Label desc = new Label(descStr);
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 14px;");

        infoCol.getChildren().addAll(title, genresLabel, desc);
        topBanner.getChildren().addAll(poster, infoCol);

        VBox controls = new VBox(14);
        controls.setPadding(new Insets(20));
        controls.setStyle("-fx-background-color: #181a20; -fx-background-radius: 14;");

        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER_LEFT);

        Label stLbl = new Label("Статус:");
        stLbl.setStyle("-fx-text-fill: white;");

        ComboBox<LibraryStatus> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(LibraryStatus.values());
        statusCombo.setValue(item.entry().status());

        Label rtLbl = new Label("Моя оценка:");
        rtLbl.setStyle("-fx-text-fill: white;");

        Rating ratingStars = new Rating(5);
        ratingStars.setRating(item.entry().rating() != null ? item.entry().rating() : 0);

        row.getChildren().addAll(stLbl, statusCombo, rtLbl, ratingStars);

        Label notesLabel = new Label("Заметки: " + (item.entry().notes() != null && !item.entry().notes().isBlank() ? item.entry().notes() : "нет заметок"));
        notesLabel.setStyle("-fx-text-fill: #8a90a2; -fx-font-size: 13px;");
        notesLabel.setWrapText(true);

        Button saveBtn = new Button("Сохранить изменения");
        saveBtn.setStyle("-fx-background-color: #ff4655; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");

        saveBtn.setOnAction(e -> {
            int rawRating = (int) Math.round(ratingStars.getRating());
            Integer newRating = rawRating > 0 ? rawRating : null;

            // TODO: напарник добавит вызовы gameService.updateEntryStatus(...) и rateGame(...)
            LibraryEntryDto updatedEntry = new LibraryEntryDto(
                    item.entry().gameId(),
                    item.entry().gameTitle(),
                    statusCombo.getValue(),
                    newRating,
                    item.entry().notes()
            );
            onItemSaved.accept(new GameItem(item.game(), updatedEntry));
            dialog.close();
        });

        controls.getChildren().addAll(row, notesLabel, saveBtn);
        layout.getChildren().addAll(topBanner, controls);

        dialog.setScene(new Scene(layout, 780, 520));
        dialog.showAndWait();
    }
}
