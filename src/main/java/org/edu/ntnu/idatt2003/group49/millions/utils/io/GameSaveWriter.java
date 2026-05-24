package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.io.IOException;
import java.nio.file.Path;

public class GameSaveWriter {
  private final ObjectMapper mapper;

  public GameSaveWriter() {
    this.mapper = new ObjectMapper();
    this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
  }

  public void write(GameSave save, Path path) throws IOException {
    if (save == null) {
      throw new IllegalArgumentException("Save data cannot be null");
    }
    if (path == null) {
      throw new IllegalArgumentException("Path cannot be null");
    }

    mapper.writeValue(path.toFile(), save);
  }
}