package org.edu.ntnu.idatt2003.group49.millions.model.exchange;

import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a share of a particular stock.
 * A share contains information about an owned stock and the quantity of shares owned,
 * and the purchase price per share.
 * The class is immutable.
 */
public class Share {
  private final Stock stock;
  private final BigDecimal quantity;
  private final BigDecimal purchasePrice;

  /**
   * Creates a share holding for a stock at a specific purchase price.
   *
   * @param stock the stock associated with the share
   * @param quantity the quantity of shares owned
   * @param purchasePrice the purchase price per share
   * @throws NullPointerException if any parameter is {@code null}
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

  @Override
  public String toString() {
    return "[stock=" + stock.getSymbol()
        + ", quantity=" + quantity
        + ", purchasePrice=" + purchasePrice
        + ", change=" + getChangeSincePurchase() + "]";
  }

  /**
   * Returns the quantity of shares owned.
   *
   * @return the quantity of shares
   */
  public Stock getStock() {
    return stock;
  }

  /**
   * Returns the quantity of shares owned.
   *
   * @return the quantity of shares
   */
  public BigDecimal getQuantity() {
    return quantity;
  }

  /**
   * returns the price per share
   *
   * @return the purchase price per share
   */
  public BigDecimal getPurchasePrice() {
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
