package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

public record ShareSave(
  String symbol,
  BigDecimal quantity,
  BigDecimal purchasePrice
) {
}
