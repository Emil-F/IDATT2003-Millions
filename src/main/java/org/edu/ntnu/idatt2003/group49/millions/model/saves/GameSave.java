package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.util.UUID;

public record GameSave(
  UUID saveId,
  String timestamp,
  String stockDataPath,
  int saveVersion,
  int currentWeek,
  PlayerSave player,
  PortfolioSave portfolio,
  TransactionArchiveSave transactionArchive
) {
}
