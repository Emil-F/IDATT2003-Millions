package org.edu.ntnu.idatt2003.group49.millions.model.exchange;

import java.math.BigDecimal;
import java.util.Objects;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;

/**
 * Represents a share of a particular stock.
 * A share contains information about an owned stock and the quantity of shares owned,
 * and the purchase price per share.
 * The class is immutable.
 */
public record Share(Stock stock, BigDecimal quantity, BigDecimal purchasePrice) {
  /**
   * Creates a share holding for a stock at a specific purchase price.
   *
   * @param stock         the stock associated with the share
   * @param quantity      the quantity of shares owned
   * @param purchasePrice the purchase price per share
   * @throws NullPointerException     if any parameter is {@code null}
   * @throws IllegalArgumentException if {@code quantity} is negative or
   *                                  {@code purchasePrice} is less than or equal to zero
   */
  public Share(Stock stock, BigDecimal quantity, BigDecimal purchasePrice) {
    this.stock = Objects.requireNonNull(stock, "Stock cannot be null");
    this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
    this.purchasePrice = Objects.requireNonNull(purchasePrice, "Purchase price cannot be null");
    if (quantity.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Quantity cannot be negative");
    }
    if (purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Purchase price cannot be negative");
    }
  }

  /**
   * Returns the quantity of shares owned.
   *
   * @return the quantity of shares
   */
  @Override
  public Stock stock() {
    return stock;
  }

  /**
   * Returns the quantity of shares owned.
   *
   * @return the quantity of shares
   */
  @Override
  public BigDecimal quantity() {
    return quantity;
  }

  /**
   * returns the price per share
   *
   * @return the purchase price per share
   */
  @Override
  public BigDecimal purchasePrice() {
    return purchasePrice;
  }

  /**
   * Calculates the percentage change from the purchase price to the stock's current sales price.
   *
   * @return the percentage change since the share was purchased
   */
  public BigDecimal getChangeSincePurchase() {
    return ChangeCalculator.calculatePercentageChange(purchasePrice, stock.getSalesPrice());
  }
}
