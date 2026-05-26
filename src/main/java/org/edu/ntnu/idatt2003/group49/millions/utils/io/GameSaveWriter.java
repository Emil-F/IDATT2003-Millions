package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Writes game save data to JSON files.
 *
 * <p>The writer stores saves in the application's saves directory using the save id
 * as the file name.</p>
 */
public class GameSaveWriter {
  static Logger logger = Logger.getLogger(GameSaveWriter.class.getName());

  private final ObjectMapper mapper;

  /**
   * Creates a game save writer.
   */
  public GameSaveWriter() {
    this.mapper = new ObjectMapper();
    this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
  }

  /**
   * Writes the given game save to a JSON file.
   *
   * <p>The save is written to the saves directory with the save id as the file name.</p>
   *
   * @param save the game save to write
   * @throws IOException if the save file cannot be created or written
   * @throws IllegalArgumentException if save is null
   */
  public void write(GameSave save) throws IOException {
    if (save == null) {
      throw new IllegalArgumentException("Save data cannot be null");
    }
    
    Path path = Path.of(
        "saves",
        save.saveId().toString() + ".json"
    );

    Path parentFolder = path.getParent();

    if (parentFolder != null) {
      Files.createDirectories(parentFolder);
    }

    mapper.writeValue(path.toFile(), save);
    logger.info("Saved game to file: " + path);
  }
}