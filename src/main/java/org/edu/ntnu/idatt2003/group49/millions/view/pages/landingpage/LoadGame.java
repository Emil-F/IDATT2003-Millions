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
import java.util.Objects;

/**
 * Landing-page subview for loading a saved game.
 *
 * <p>The view displays available saves, tracks the selected save, and delegates loading
 * to the game controller when the user confirms.</p>
 */
public class LoadGame extends MillionsView {
  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  private final TableSelectionModel<GameSave> selectionModel;

  private final LoadGameTable loadGameTable;
  private GameSave selectedSave;

  private final Button loadGameBtn = LandingPageView.createMenuButton("Load Game");

  /**
   * Creates a load-game view.
   *
   * @param navigator the navigator used to return to the landing page or open the dashboard
   * @param gameController the controller used to load the selected save
   * @param saveFileHandler the handler used to read available save files
   * @throws NullPointerException if navigator, gameController, or saveFileHandler is null
   */
  public LoadGame(Navigator navigator, GameController gameController, MillionsSaveFileHandler saveFileHandler) {
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.gameController = Objects.requireNonNull(gameController, "gameController cannot be null");
    this.saveFileHandler = Objects.requireNonNull(saveFileHandler, "saveFileHandler cannot be null");
    this.selectionModel = new TableSelectionModel<>();
    this.loadGameTable = new LoadGameTable(new GameSaveColumnFactory(), selectionModel);

    loadGameBtn.setOnAction(e -> handleLoadGame());

    getChildren().add(build());
  }

  /**
   * Builds the load-game layout.
   *
   * @return the pane containing the save table and load controls
   */
  @Override
  protected Pane build() {
    selectionModel.selectedItemProperty().addListener((obs, oldSave, newSave) -> {
      selectedSave = newSave;
      updateLoadGameButton();
    });

    StackPane overlay = new StackPane();
    overlay.getStyleClass().add("landing-overlay");

    VBox form = new VBox();
    form.getStyleClass().add("load-game-form");

    Label title = new Label("Load Game");
    title.getStyleClass().add("landing-title");

    Label selectedCSVLabel = new Label("No CSV file selected");
    selectedCSVLabel.getStyleClass().add("landing-label");

    Button backButton = LandingPageView.createBackButton();
    backButton.setOnAction(e -> navigator.goToLandingPage());

    loadGameTable.setMaxWidth(750);

    form.getChildren().addAll(
      title,
      loadGameTable,
      loadGameBtn,
      backButton
    );

    updateTable();
    updateLoadGameButton();
    overlay.getChildren().add(form);
    return overlay;
  }

  private void updateTable() {
    loadGameTable.setItems(saveFileHandler.readAllSaveFiles(Path.of("saves/")));
  }

  private void updateLoadGameButton() {
    System.out.println(selectedSave);
    if (selectedSave == null) {
      loadGameBtn.setDisable(true);
      return;
    }

    loadGameBtn.setDisable(false);
  }

  private void handleLoadGame() {
    gameController.loadGame(selectedSave);
    navigator.goToDashboard();
  }
}
