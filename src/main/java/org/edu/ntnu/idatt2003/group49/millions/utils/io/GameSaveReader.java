package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class GameSaveReader {
  private final ObjectMapper mapper;

  public GameSaveReader() {
    this.mapper = new ObjectMapper();
  }

  public GameSave read(Path path) throws IOException {
    if (path == null) {
      throw new IllegalArgumentException("Path cannot be null");
    }

    return mapper.readValue(path.toFile(), GameSave.class);
  }

  public List<GameSave> readAll(Path savesDirectory) throws IOException {
    if (savesDirectory == null) {
      throw new IllegalArgumentException("Saves directory cannot be null");
    }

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