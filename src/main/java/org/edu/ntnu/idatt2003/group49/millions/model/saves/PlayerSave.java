package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

public record PlayerSave(
  String name,
  BigDecimal startingMoney,
  BigDecimal money,
  BigDecimal netWorth
) {
}
