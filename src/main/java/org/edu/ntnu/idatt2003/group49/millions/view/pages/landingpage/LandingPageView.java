package org.edu.ntnu.idatt2003.group49.millions.view.pages.landingpage;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.Objects;
import java.util.logging.Logger;


/**
 * Landing page view shown before a game session starts.
 *
 * <p>The view displays the main menu and opens the new-game or load-game screens
 * when the corresponding menu buttons are selected.</p>
 */
public class LandingPageView extends MillionsView {

  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  private final NewGame newGameScreen;
  private final LoadGame loadGameScreen;

  /**
   * Creates a landing page view.
   *
   * @param navigator the navigator used by landing-page subviews
   * @param gameController the controller used to start and load games
   * @param saveFileHandler the handler used to access saved games
   * @throws NullPointerException if navigator, gameController, or saveFileHandler is null
   */
  public LandingPageView(
      Navigator navigator,
      GameController gameController,
      MillionsSaveFileHandler saveFileHandler) {
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.gameController = Objects.requireNonNull(gameController, "gameController cannot be null");
    this.saveFileHandler = Objects.requireNonNull(saveFileHandler, "saveFileHandler cannot be null");

    this.newGameScreen = new NewGame(navigator, gameController);
    this.loadGameScreen = new LoadGame(navigator, gameController, saveFileHandler);

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/landingPage.css"),
        "landing page stylesheet not found"
    ).toExternalForm());

    getChildren().add(build());
  }

  /**
   * Builds the landing page layout.
   *
   * @return the pane containing the landing page menu
   */
  @Override
  protected Pane build() {
    StackPane body = new StackPane();
    body.getStyleClass().add("landing-body");

    Button startGameBtn = createMenuButton("Start Game");
    startGameBtn.setOnAction(event -> body.getChildren().add(newGameScreen));
    Button loadGameBtn = createMenuButton("Load Game");
    loadGameBtn.setOnAction(e -> body.getChildren().add(loadGameScreen));
    Button exitGameBtn = createMenuButton("Exit Game");
    exitGameBtn.setOnAction(e -> Platform.exit());

    VBox menu = new VBox(startGameBtn, loadGameBtn, exitGameBtn);
    menu.getStyleClass().add("landing-menu");

    body.getChildren().add(menu);
    return body;
  }

  /**
   * Creates a styled landing-page menu button.
   *
   * @param text the button text
   * @return a styled menu button
   */
  public static Button createMenuButton(String text) {
    Button button = new Button(text);
    button.getStyleClass().add("landing-button");
    return button;
  }

  /**
   * Creates a styled back button for landing-page subviews.
   *
   * @return a styled back button
   */
  public static Button createBackButton() {
    Button backButton = new Button("Go Back");
    backButton.getStyleClass().addAll("landing-button", "back-button");
    return backButton;
  }
}

