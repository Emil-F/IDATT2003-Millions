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


public class LandingPageView extends MillionsView {
  static Logger logger = Logger.getLogger(LandingPageView.class.getName());

  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  private final NewGame newGameScreen;
  private final LoadGame loadGameScreen;

  public LandingPageView(Navigator navigator, GameController gameController, MillionsSaveFileHandler saveFileHandler) {
    this.navigator = navigator;
    this.gameController = gameController;
    this.saveFileHandler = saveFileHandler;

    this.newGameScreen = new NewGame(navigator, gameController);
    this.loadGameScreen = new LoadGame(navigator, gameController, saveFileHandler);

    getStylesheets().add(Objects.requireNonNull(
            getClass().getResource("/styles/landingPage.css")
    ).toExternalForm());
    getChildren().add(build());
  }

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

  public static Button createMenuButton(String text) {
    Button button = new Button(text);
    button.getStyleClass().add("landing-button");
    return button;
  }

  public static Button createBackButton() {
    Button backButton = new Button("Go Back");
    backButton.getStyleClass().addAll("landing-button", "back-button");
    return backButton;
  }
}

