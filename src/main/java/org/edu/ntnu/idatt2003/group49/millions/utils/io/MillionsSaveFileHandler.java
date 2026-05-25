package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.nio.file.Path;
import java.util.List;

public interface MillionsSaveFileHandler {
  GameSave readSaveFile(Path path);
  List<GameSave> readAllSaveFiles(Path path);
  void saveGame(GameSave save);
}
