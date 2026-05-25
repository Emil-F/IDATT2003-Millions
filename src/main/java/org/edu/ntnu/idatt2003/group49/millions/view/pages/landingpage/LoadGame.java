package org.edu.ntnu.idatt2003.group49.millions.view.pages.landingpage;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.LoadGameTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.GameSaveColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.nio.file.Path;

public class LoadGame extends MillionsView {
  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  private final LoadGameTable loadGameTable;
  private GameSave selectedSave;

  public LoadGame(Navigator navigator, GameController gameController, MillionsSaveFileHandler saveFileHandler) {
    this.navigator = navigator;
    this.gameController = gameController;
    this.saveFileHandler = saveFileHandler;
    TableSelectionModel<GameSave> selectionModel = new TableSelectionModel<>();
    this.loadGameTable = new LoadGameTable(new GameSaveColumnFactory(), selectionModel);

    selectionModel.selectedItemProperty().addListener((obs, oldSave, newSave) -> {
      selectedSave = newSave;
    });

    getChildren().add(build());
  }

  @Override
  protected Pane build() {
    StackPane overlay = new StackPane();
    overlay.getStyleClass().add("landing-overlay");

    VBox form = new VBox();
    form.getStyleClass().add("new-game-form");

    Label title = new Label("Load Game");
    title.getStyleClass().add("landing-title");

    Label selectedCSVLabel = new Label("No CSV file selected");
    selectedCSVLabel.getStyleClass().add("landing-label");

    Button continueBtn = LandingPageView.createMenuButton("Load Game");
    continueBtn.setOnAction(event -> handleLoadGame());

    Button backButton = LandingPageView.createBackButton();
    backButton.setOnAction(e -> navigator.goToLandingPage());

    form.getChildren().addAll(
      title,
      loadGameTable,
      continueBtn,
      backButton
    );

    updateTable();
    overlay.getChildren().add(form);
    return overlay;
  }

  private void updateTable() {
    loadGameTable.setItems(saveFileHandler.readAllSaveFiles(Path.of("saves/")));
  }

  private void handleLoadGame() {
    gameController.loadGame(selectedSave);
    navigator.goToDashboard();
  }
}
