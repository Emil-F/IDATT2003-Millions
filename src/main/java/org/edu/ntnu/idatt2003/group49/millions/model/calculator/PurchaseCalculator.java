package org.edu.ntnu.idatt2003.group49.millions.model.calculator;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calculates the monetary values for a purchase transaction.
 *
 * <p>The calculator uses the purchase price and quantity from a {@link Share}
 * to calculate gross cost, commission, tax, total cost, and transaction-specific
 * values required by {@link TransactionCalculator}.
 */
public class PurchaseCalculator implements TransactionCalculator {
  private final BigDecimal purchasePrice;
  private final BigDecimal quantity;

  /**
   * Creates a calculator for a purchase of the given share.
   *
   * <p>The relevant values are copied from the share when the calculator is created.
   *
   * @param share the share being purchased
   * @throws NullPointerException if {@code share} is {@code null}
   */
  public PurchaseCalculator(Share share) {
    Objects.requireNonNull(share, "'share' cannot be null");
    this.purchasePrice = share.getPurchasePrice();
    this.quantity      = share.getQuantity();
  }

  /**
   * Calculates the gross purchase value before commission and tax.
   *
   * @return the purchase price multiplied by the quantity
   */
  @Override
  public BigDecimal calculateGross() {
    return purchasePrice.multiply(quantity);
  }

  /**
   * Calculates the commission charged for the purchase.
   *
   * @return the purchase commission, rounded to two decimal places
   */
  @Override
  public BigDecimal calculateCommission() {
    BigDecimal commissionRate = new BigDecimal("0.005");

    return calculateGross()
        .multiply(commissionRate)
        .setScale(2, RoundingMode.HALF_UP);
  }

  /**
   * Returns the tax for the purchase.
   *
   * <p>Purchases are not taxed.
   *
   * @return zero, because purchases have no tax
   */
  @Override
  public BigDecimal calculateTax() {
    return BigDecimal.ZERO;
  }

  /**
   * Calculates the total purchase cost including commission and tax.
   *
   * @return the gross purchase value plus commission and tax
   */
  @Override
  public BigDecimal calculateTotal() {
    return calculateGross()
        .add(calculateCommission())
        .add(calculateTax());
  }

  /**
   * Returns the purchase price per share.
   *
   * @return the unit purchase price
   */
  @Override
  public BigDecimal calculateUnitPrice() {
    return purchasePrice;
  }

  /**
   * Returns the realized gain or loss for the purchase.
   *
   * <p>A purchase does not realize any gain or loss.
   *
   * @return zero, because gains and losses are only realized on sale
   */
  @Override
  public BigDecimal calculateGainOrLoss() {
    return BigDecimal.ZERO;
  }
}
