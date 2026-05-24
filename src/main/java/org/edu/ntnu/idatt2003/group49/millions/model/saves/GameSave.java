package org.edu.ntnu.idatt2003.group49.millions.model.saves;

public record GameSave(
  int saveVersion,
  int currentWeek,
  PlayerSave player
) {
}
