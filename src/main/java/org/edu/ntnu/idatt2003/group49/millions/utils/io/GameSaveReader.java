package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

/**
 * Reads saved game data from JSON files.
 *
 * <p>The reader uses Jackson to deserialize save files into {@link GameSave} records.</p>
 */
public class GameSaveReader {
  private final ObjectMapper mapper;

  /**
   * Creates a game save reader.
   */
  public GameSaveReader() {
    this.mapper = new ObjectMapper();
  }

  /**
   * Reads a single game save from the given JSON file.
   *
   * @param path the path to the save file
   * @return the game save read from the file
   * @throws IOException if the file cannot be read or parsed
   * @throws NullPointerException if path is null
   */
  public GameSave read(Path path) throws IOException {
    Objects.requireNonNull(path, "path cannot be null");
    return mapper.readValue(path.toFile(), GameSave.class);
  }

  /**
   * Reads all JSON game saves from the given directory.
   *
   * <p>If the directory does not exist, an empty list is returned.</p>
   *
   * @param savesDirectory the directory containing save files
   * @return the game saves found in the directory
   * @throws IOException if the directory cannot be searched
   * @throws NullPointerException if savesDirectory is null
   * @throws IllegalStateException if one of the save files cannot be read or parsed
   */
  public List<GameSave> readAll(Path savesDirectory) throws IOException {
    Objects.requireNonNull(savesDirectory, "savesDirectory cannot be null");

    if (!Files.exists(savesDirectory)) {
      return List.of();
    }

    try (var paths = Files.walk(savesDirectory)) {
      return paths
        .filter(Files::isRegularFile)
        .filter(path -> path.toString().endsWith(".json"))
        .map(this::readUnchecked)
        .sorted(Comparator.comparing(save -> save.player().name()))
        .toList();
    }
  }

  private GameSave readUnchecked(Path path) {
    try {
      return read(path);
    } catch (IOException e) {
      throw new IllegalStateException("Could not read save file: " + path, e);
    }
  }
}
