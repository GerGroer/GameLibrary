package org.example.steamlib.client.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public final class LogoutConfirmDialog {

    private LogoutConfirmDialog() {}

    public static void show(Stage owner, String displayName, Runnable onConfirmLogout) {
        Stage confirmStage = new Stage();
        confirmStage.initOwner(owner);
        confirmStage.initModality(Modality.APPLICATION_MODAL);
        confirmStage.initStyle(StageStyle.UNDECORATED);

        VBox box = new VBox(18);
        box.setPadding(new Insets(26));
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #1e212b; -fx-background-radius: 14; -fx-border-color: #343949; -fx-border-radius: 14;");

        Label title = new Label("Выход из аккаунта");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label msg = new Label("Вы действительно хотите выйти из профиля " + displayName + "?");
        msg.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");
        msg.setWrapText(true);

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Отмена");
        cancelBtn.setStyle("-fx-background-color: #2b2f3a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 20; -fx-background-radius: 8; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> confirmStage.close());

        Button confirmBtn = new Button("Да, выйти");
        confirmBtn.setStyle("-fx-background-color: #66c0f4; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 20; -fx-background-radius: 8; -fx-cursor: hand;");
        confirmBtn.setOnAction(e -> {
            confirmStage.close();
            onConfirmLogout.run();
        });

        buttons.getChildren().addAll(cancelBtn, confirmBtn);
        box.getChildren().addAll(title, msg, buttons);

        Scene scene = new Scene(box, 380, 175);
        scene.setFill(Color.TRANSPARENT);
        confirmStage.setScene(scene);
        confirmStage.showAndWait();
    }
}
