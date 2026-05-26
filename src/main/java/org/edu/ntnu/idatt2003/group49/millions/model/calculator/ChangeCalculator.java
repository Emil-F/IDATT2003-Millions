package org.edu.ntnu.idatt2003.group49.millions.model.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calculates percentage changes between price values.
 *
 * <p>The calculator is stateless and uses {@link BigDecimal} to avoid
 * floating-point precision errors in financial calculations.
 */
public class ChangeCalculator {

  private ChangeCalculator() {}

  /**
   * Calculates the percentage change from a start price to a current price.
   *
   * <p>The calculation uses {@code ((currentPrice - startPrice) / startPrice) * 100}.
   * The fractional change is rounded to four decimal places before it is converted
   * to a percentage.
   *
   * @param startPrice the original price used as the comparison basis
   * @param currentPrice the price to compare against the start price
   * @return the percentage change from {@code startPrice} to {@code currentPrice}
   * @throws NullPointerException if {@code startPrice} or {@code currentPrice} is {@code null}
   * @throws IllegalArgumentException if {@code startPrice} is zero
   */
  public static BigDecimal calculatePercentageChange(BigDecimal startPrice,
                                                     BigDecimal currentPrice) {
    Objects.requireNonNull(startPrice, "startPrice must not be null");
    Objects.requireNonNull(currentPrice, "currentPrice must not be null");

    if (startPrice.compareTo(BigDecimal.ZERO) == 0) {
      throw new IllegalArgumentException("startPrice cannot be zero");
    }

    return currentPrice
      .subtract(startPrice)
      .divide(startPrice, 4, RoundingMode.HALF_UP)
      .multiply(BigDecimal.valueOf(100));
  }
}
