package org.edu.ntnu.idatt2003.group49.millions;

import javafx.scene.layout.BorderPane;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.NavController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.edu.ntnu.idatt2003.group49.millions.helper.ViewFactory;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.CSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsCSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.SaveFileHandler;

/**
 * Main JavaFX application class for Millions.
 *
 * <p>The application initializes file handlers, controllers, navigation, and the root layout
 * before showing the primary stage.</p>
 */
public class MillionsApp extends Application {
  private GameController gameController;
  private Scene scene;
  private BorderPane root;
  private NavController nav;

  /**
   * Starts the JavaFX application window.
   *
   * @param stage the primary stage provided by JavaFX
   */
  @Override
  public void start(Stage stage) {
    nav.goToLandingPage();

    this.scene = new Scene(root,1024, 768);
    gameController.setScene(scene);
    stage.setFullScreen(true);
    stage.setTitle("Millions");
    stage.setScene(scene);
    stage.show();
  }

  /**
   * Initializes application dependencies before the JavaFX stage is shown.
   */
  @Override
  public void init() {
    MillionsCSVFileHandler csvFileHandler = new CSVFileHandler();
    MillionsSaveFileHandler saveFileHandler = new SaveFileHandler();
    this.gameController = new GameController(csvFileHandler, saveFileHandler);
    this.root = new BorderPane();
    this.nav = new NavController(root);

    ViewFactory viewFactory = new ViewFactory(nav, gameController, saveFileHandler);
    this.nav.setViewFactory(viewFactory);
  }

  /**
   * Launches the Millions application.
   *
   * @param args command-line arguments passed to the JavaFX launcher
   */
  static void main(String[] args) {
    launch(args);
  }
}
