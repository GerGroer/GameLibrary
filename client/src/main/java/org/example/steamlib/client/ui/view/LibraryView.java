package org.example.steamlib.client.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.steamlib.client.ui.component.FullGameDialog;
import org.example.steamlib.client.ui.component.GameGridCard;
import org.example.steamlib.client.ui.component.QuickGamePopOver;
import org.example.steamlib.client.ui.model.GameItem;
import org.example.steamlib.common.dto.LibraryStatus;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class LibraryView extends SplitPane {

    private final FlowPane cardsPane = new FlowPane(18, 18);
    private final List<GameItem> allGames;
    private final Stage ownerStage;
    private final Consumer<GameItem> onGameUpdated;
    private LibraryStatus selectedStatus = null;
    private String sortMode = "По умолчанию";

    public LibraryView(Stage ownerStage, List<GameItem> games, Consumer<GameItem> onGameUpdated) {
        this.ownerStage = ownerStage;
        this.allGames = games;
        this.onGameUpdated = onGameUpdated;

        // Левая боковая панель (как в Steam)
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(16));
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: #16181e;");

        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по названию...");
        searchField.getStyleClass().add("dark-input");

        ListView<GameItem> sideList = new ListView<>();
        sideList.getItems().addAll(allGames);
        sideList.setStyle("-fx-background-color: transparent; -fx-control-inner-background: #16181e;");
        VBox.setVgrow(sideList, Priority.ALWAYS);

        sideList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GameItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item.title());
                    setStyle("-fx-text-fill: #e2e8f0; -fx-padding: 6 8; -fx-font-size: 13px; -fx-cursor: hand;");
                    setOnMouseClicked(e -> {
                        if (e.getClickCount() == 2) {
                            FullGameDialog.show(ownerStage, item, updated -> {
                                onGameUpdated.accept(updated);
                                renderGrid(searchField.getText().toLowerCase().trim());
                            });
                        } else {
                            QuickGamePopOver.show(this, item, updated -> {
                                onGameUpdated.accept(updated);
                                renderGrid(searchField.getText().toLowerCase().trim());
                            });
                        }
                    });
                }
            }
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = newVal.toLowerCase().trim();
            sideList.getItems().setAll(
                    allGames.stream().filter(g -> g.title().toLowerCase().contains(q)).toList()
            );
            renderGrid(q);
        });

        sidebar.getChildren().addAll(searchField, sideList);

        // Правая область (сетка IGM.GG + фильтры и сортировка)
        VBox rightArea = new VBox(20);
        rightArea.setPadding(new Insets(24, 32, 32, 32));

        HBox topControls = new HBox(12);
        topControls.setAlignment(Pos.CENTER_LEFT);

        Label header = new Label("Коллекция игр");
        header.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(
                "По умолчанию",
                "По названию (А–Я)",
                "По названию (Я–А)",
                "По оценке (высокая → низкая)"
        );
        sortBox.setValue("По умолчанию");
        sortBox.getStyleClass().add("dark-combo");
        sortBox.setOnAction(e -> {
            sortMode = sortBox.getValue();
            renderGrid(searchField.getText().toLowerCase().trim());
        });

        topControls.getChildren().addAll(header, topSpacer, sortBox);

        HBox filterBar = createFilterPills(searchField);
        renderGrid("");

        rightArea.getChildren().addAll(topControls, filterBar, cardsPane);

        ScrollPane rightScroll = new ScrollPane(rightArea);
        rightScroll.setFitToWidth(true);

        this.getItems().addAll(sidebar, rightScroll);
        this.setDividerPositions(0.22);
    }

    private HBox createFilterPills(TextField searchField) {
        HBox bar = new HBox(10);
        Button allBtn = createPill("Все", null, bar, searchField);
        allBtn.getStyleClass().setAll("filter-pill-active");

        bar.getChildren().addAll(
                allBtn,
                createPill("Играю", LibraryStatus.PLAYING, bar, searchField),
                createPill("Пройдено", LibraryStatus.COMPLETED, bar, searchField),
                createPill("В планах", LibraryStatus.BACKLOG, bar, searchField),
                createPill("Брошено", LibraryStatus.DROPPED, bar, searchField)
        );
        return bar;
    }

    private Button createPill(String text, LibraryStatus status, HBox bar, TextField searchField) {
        Button btn = new Button(text);
        btn.getStyleClass().add("filter-pill");
        btn.setOnAction(e -> {
            selectedStatus = status;
            bar.getChildren().forEach(n -> n.getStyleClass().setAll("filter-pill"));
            btn.getStyleClass().setAll("filter-pill-active");
            renderGrid(searchField.getText().toLowerCase().trim());
        });
        return btn;
    }

    private void renderGrid(String query) {
        cardsPane.getChildren().clear();

        Comparator<GameItem> comparator = switch (sortMode) {
            case "По названию (А–Я)" -> Comparator.comparing(GameItem::title, String.CASE_INSENSITIVE_ORDER);
            case "По названию (Я–А)" -> Comparator.comparing(GameItem::title, String.CASE_INSENSITIVE_ORDER).reversed();
            case "По оценке (высокая → низкая)" -> Comparator.comparing(
                    (GameItem g) -> g.entry().rating() != null ? g.entry().rating() : -1
            ).reversed();
            default -> (a, b) -> 0;
        };

        allGames.stream()
                .filter(g -> selectedStatus == null || g.entry().status() == selectedStatus)
                .filter(g -> query.isEmpty() || g.title().toLowerCase().contains(query))
                .sorted(comparator)
                .forEach(item -> cardsPane.getChildren().add(
                        new GameGridCard(
                                item,
                                full -> FullGameDialog.show(ownerStage, full, updated -> {
                                    onGameUpdated.accept(updated);
                                    renderGrid(query);
                                }),
                                (node, quick) -> QuickGamePopOver.show(node, quick, updated -> {
                                    onGameUpdated.accept(updated);
                                    renderGrid(query);
                                })
                        )
                ));
    }
}
