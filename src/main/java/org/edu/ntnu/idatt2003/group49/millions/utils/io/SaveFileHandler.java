package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

/**
 * File handler for reading and writing game save files.
 *
 * <p>The handler delegates JSON serialization and deserialization to {@link GameSaveReader}
 * and {@link GameSaveWriter}.</p>
 */
public class SaveFileHandler implements MillionsSaveFileHandler {
  static Logger logger = Logger.getLogger(SaveFileHandler.class.getName());
  private final GameSaveReader reader = new GameSaveReader();
  private final GameSaveWriter writer = new GameSaveWriter();

  /**
   * Reads a single game save from the given file.
   *
   * @param path the path to the save file
   * @return the game save read from the file
   * @throws NullPointerException if path is null
   * @throws IllegalStateException if the save file cannot be read or parsed
   */
  @Override
  public GameSave readSaveFile(Path path) {
    try {
      return reader.read(path);
    } catch (IOException e) {
      logger.severe("Could not read save file: " + e.getMessage());
      throw new IllegalStateException("Could not read save file: " + path, e);
    }
  }

  /**
   * Reads all game saves from the given directory.
   *
   * @param path the directory containing save files
   * @return the game saves found in the directory
   * @throws NullPointerException if path is null
   * @throws IllegalStateException if the save directory cannot be read
   *      or a save file cannot be parsed
   */
  @Override
  public List<GameSave> readAllSaveFiles(Path path) {
    try {
      return reader.readAll(path);
    } catch (IOException e) {
      logger.severe("Could not read all save files. " + e.getMessage());
      throw new IllegalStateException("Could not read save files from: " + path, e);
    }
  }

  /**
   * Saves the given game save.
   *
   * @param save the game save to write
   * @throws IllegalArgumentException if save is null
   * @throws IllegalStateException if the save file cannot be written
   */
  @Override
  public void saveGame(GameSave save) {
    try {
      writer.write(save);
    } catch (IOException e) {
      logger.severe("Could not save game. " + e.getMessage());
      throw new IllegalStateException("Could not save game", e);
    }
  }
}
