package org.edu.ntnu.idatt2003.group49.millions.helper;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Registers keyboard shortcuts for gameplay actions.
 *
 * <p>The handler listens to key events on a JavaFX scene and maps supported keys to
 * controller actions. It tracks pressed keys to avoid repeated actions while a key is held.</p>
 */
public class KeyboardInputHandler {
  private final Set<KeyCode> pressedKeys = new HashSet<>();

  /**
   * Creates a keyboard input handler and registers its event filters on the given scene.
   *
   * <p>The space key advances the exchange, and the escape key saves the active game.</p>
   *
   * @param scene the scene receiving keyboard events
   * @param exchangeController the controller used to advance the exchange
   * @param gameController the controller used to save the game
   * @throws NullPointerException if scene, exchangeController, or gameController is null
   */
  public KeyboardInputHandler(Scene scene, ExchangeController exchangeController, GameController gameController) {
    Objects.requireNonNull(scene, "scene cannot be null");
    Objects.requireNonNull(exchangeController, "exchangeController cannot be null");
    Objects.requireNonNull(gameController, "gameController cannot be null");
    scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
      KeyCode code = event.getCode();

      if (pressedKeys.contains(code)) {
        return;
      }

      pressedKeys.add(code);

      if (code == KeyCode.SPACE) {
        exchangeController.advance();
        event.consume();
      }

      if (code == KeyCode.ESCAPE) {
        gameController.saveGame();
      }
    });

    scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
      pressedKeys.remove(event.getCode());
    });
  }
}
