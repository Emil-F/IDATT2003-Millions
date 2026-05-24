package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PlayerSave;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GameSaveWriterTest {

  @Test
  void write() throws IOException {
    GameSaveWriter writer = new GameSaveWriter();

    writer.write(new GameSave(1, 1, new PlayerSave("Emil", BigDecimal.valueOf(100), BigDecimal.valueOf(500))), Path.of("src/main/resources/test/" + LocalDate.now() + "-savetest.json"));
  }
}