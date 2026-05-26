package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.nio.file.Path;
import java.util.List;

/**
 * Defines operations for reading and writing game save files.
 */
public interface MillionsSaveFileHandler {
  /**
   * Reads a single game save from the given file.
   *
   * @param path the path to the save file
   * @return the game save read from the file
   * @throws NullPointerException if path is null
   * @throws IllegalStateException if the save file cannot be read or parsed
   */
  GameSave readSaveFile(Path path);

  /**
   * Reads all game saves from the given directory.
   *
   * @param path the directory containing save files
   * @return the game saves found in the directory
   * @throws NullPointerException if path is null
   * @throws IllegalStateException if the save directory cannot be searched
   */
  List<GameSave> readAllSaveFiles(Path path);

  /**
   * Saves the given game save.
   *
   * @param save the game save to write
   * @throws IllegalArgumentException if save is null
   * @throws IllegalStateException if the save file cannot be written
   */
  void saveGame(GameSave save);
}
