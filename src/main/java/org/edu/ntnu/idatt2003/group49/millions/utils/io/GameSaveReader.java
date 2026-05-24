package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Path;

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
}