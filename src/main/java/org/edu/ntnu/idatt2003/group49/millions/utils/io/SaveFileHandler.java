package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

public class SaveFileHandler implements MillionsSaveFileHandler {
  static Logger logger = Logger.getLogger(SaveFileHandler.class.getName());
  private final GameSaveReader reader = new GameSaveReader();
  private final GameSaveWriter writer = new GameSaveWriter();

  @Override
  public GameSave readSaveFile(Path path) {
    try {
      return reader.read(path);
    } catch (IOException e) {
      logger.severe("Could not read save file: " + e.getMessage());
      return null;
    }
  }

  @Override
  public List<GameSave> readAllSaveFiles(Path path) {
    try {
      return reader.readAll(path);
    } catch (IOException e) {
      logger.severe("Could not read all save files. " + e.getMessage());
      return null;
    }
  }

  @Override
  public void saveGame(GameSave save) {
    try {
      writer.write(save);
    } catch (IOException e) {
      logger.severe("Could not save game. " + e.getMessage());
    }
  }
}
