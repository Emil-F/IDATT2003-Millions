package org.edu.ntnu.idatt2003.group49.millions.model.calculator;

import java.math.BigDecimal;

/**
 * Defines common financial calculations for a transaction.
 *
 * <p>Implementations provide transaction-specific calculations for purchases,
 * sales, and any other transaction type that needs gross value, commission,
 * tax, total value, unit price, and realized gain or loss.
 */
public interface TransactionCalculator {

  /**
   * Calculates the transaction value before commission and tax.
   *
   * @return the gross transaction value
   */
  BigDecimal calculateGross();

  /**
   * Calculates the commission charged for the transaction.
   *
   * @return the commission amount
   */
  BigDecimal calculateCommission();

  /**
   * Calculates the tax amount for the transaction.
   *
   * @return the tax amount
   */
  BigDecimal calculateTax();

  /**
   * Calculates the final transaction amount after commission and tax.
   *
   * <p>For purchases, this is the total cost. For sales, this is the payout
   * after commission and tax.
   *
   * @return the final transaction amount
   */
  BigDecimal calculateTotal();

  /**
   * Returns the unit price used by the transaction.
   *
   * <p>For purchases, this is the purchase price per unit. For sales, this is
   * the sale price per unit.
   *
   * @return the transaction unit price
   */
  BigDecimal calculateUnitPrice();

  /**
   * Calculates the realized gain or loss for the transaction.
   *
   * <p>Transactions that do not realize a gain or loss should return zero.
   *
   * @return the realized gain or loss
   */
  BigDecimal calculateGainOrLoss();
}
