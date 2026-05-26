package org.edu.ntnu.idatt2003.group49.millions.model.calculator;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calculates the monetary values for a sale transaction.
 *
 * <p>The calculator uses the current sales price and quantity from a {@link Share}
 * to calculate gross sale value, commission, realized gain or loss, tax, total payout,
 * and unit sale price.
 */
public class SaleCalculator implements TransactionCalculator {
  private final BigDecimal totalPurchaseCost;
  private final BigDecimal salesPrice;
  private final BigDecimal quantity;

  /**
   * Creates a sale calculator using the share's purchase price and quantity
   * as the total purchase cost.
   *
   * @param share the share being sold
   * @throws NullPointerException if {@code share} is {@code null}
   */
  public SaleCalculator(Share share) {
    this(Objects.requireNonNull(share, "'share' cannot be null"),
            share.getPurchasePrice().multiply(share.getQuantity())
    );
  }

  /**
   * Creates a sale calculator with an explicitly provided total purchase cost.
   *
   * <p>This constructor is useful when a sale contains shares bought at different
   * prices and the purchase cost has already been aggregated.
   *
   * @param share the share being sold
   * @param totalPurchaseCost the total original purchase cost for the sold shares
   * @throws NullPointerException if {@code share} or {@code totalPurchaseCost} is {@code null}
   * @throws IllegalArgumentException if {@code totalPurchaseCost} is negative
   */
  public SaleCalculator(Share share, BigDecimal totalPurchaseCost) {
    Objects.requireNonNull(share, "'share' cannot be null");
    Objects.requireNonNull(totalPurchaseCost, "'totalPurchaseCost' cannot be null");

    if (totalPurchaseCost.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("totalPurchaseCost cannot be negative");
    }

    this.totalPurchaseCost = totalPurchaseCost;
    this.salesPrice = share.getStock().getSalesPrice();
    this.quantity = share.getQuantity();
  }

  /**
   * Calculates the gross sale value before commission and tax.
   *
   * @return the current sales price multiplied by the quantity
   */
  @Override
  public BigDecimal calculateGross() {
    return salesPrice.multiply(quantity);
  }


  /**
   * Calculates the commission charged for the sale.
   *
   * @return the sale commission, rounded to two decimal places
   */
  @Override
  public BigDecimal calculateCommission() {
    BigDecimal commissionRate = new BigDecimal("0.01");

    return calculateGross()
        .multiply(commissionRate)
        .setScale(2, RoundingMode.HALF_UP);
  }

  /**
   * Calculates the realized gain or loss after commission.
   *
   * @return the gross sale value minus commission and original purchase cost
   */
  @Override
  public BigDecimal calculateGainOrLoss() {
    return calculateGross()
        .subtract(calculateCommission())
        .subtract(totalPurchaseCost);
  }

  /**
   * Calculates the tax on a positive realized gain.
   *
   * @return the tax amount, or zero if the sale has no gain
   */
  @Override
  public BigDecimal calculateTax() {
    BigDecimal gain = calculateGainOrLoss();

    if (gain.compareTo(BigDecimal.ZERO) <= 0) {
      return BigDecimal.ZERO;
    }

    BigDecimal taxRate = new BigDecimal("0.30");
    return taxRate.multiply(gain);
  }

  /**
   * Calculates the total sale payout after commission and tax.
   *
   * @return the gross sale value minus commission and tax
   */
  @Override
  public BigDecimal calculateTotal() {
    return calculateGross()
        .subtract(calculateCommission())
        .subtract(calculateTax());
  }

  /**
   * Returns the sale price per share.
   *
   * @return the unit sale price
   */
  @Override
  public BigDecimal calculateUnitPrice() {
    return salesPrice;
  }
}
