package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PlayerSave;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class GameSaveWriter {
  static Logger logger = Logger.getLogger(GameSaveWriter.class.getName());

  private final ObjectMapper mapper;

  public GameSaveWriter() {
    this.mapper = new ObjectMapper();
    this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
  }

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