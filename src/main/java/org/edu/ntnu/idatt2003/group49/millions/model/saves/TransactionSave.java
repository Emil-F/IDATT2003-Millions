package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

public record TransactionSave(
  String symbol,
  BigDecimal quantity,
  BigDecimal purchasePrice,
  int week,
  boolean commited,
  String type
) {
}
