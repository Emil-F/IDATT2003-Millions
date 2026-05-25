package org.edu.ntnu.idatt2003.group49.millions.helper;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;

import java.util.HashSet;
import java.util.Set;

public class KeyboardInputHandler {
  private final Set<KeyCode> pressedKeys = new HashSet<>();

  public KeyboardInputHandler(Scene scene, ExchangeController exchangeController, GameController gameController) {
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
