package org.edu.ntnu.idatt2003.group49.millions.model.player;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.SaleCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.SaleAllocation;

/**
 * Represents a player's portfolio of owned shares.
 *
 * <p>The portfolio stores share lots in insertion order, calculates current
 * portfolio value, tracks historical portfolio values, and supports planning
 * and applying sales across owned share lots.
 */
public class Portfolio {

  private List<Share> shares;
  private Map<Integer, BigDecimal> valueMap;

  /**
   * Creates an empty portfolio.
   */
  public Portfolio() {
    shares = new ArrayList<>();
    valueMap = new LinkedHashMap<>();
  }

  /**
   * Adds a share lot to the portfolio.
   *
   * @param share the share lot to add
   * @throws NullPointerException if {@code share} is {@code null}
   */
  public void addShare(Share share) {
    Objects.requireNonNull(share, "'share' cannot be null");

    shares.add(share);
  }

  /**
   * Removes a share lot from the portfolio.
   *
   * @param share the share lot to remove
   * @throws NullPointerException if {@code share} is {@code null}
   */
  public void removeShare(Share share) {
    shares.remove(
        Objects.requireNonNull(share, "'share' cannot be null")
    );
  }

  /**
   * Returns all share lots in the portfolio.
   *
   * @return an immutable list of the portfolio's share lots
   */
  public List<Share> getShares() {
    return List.copyOf(shares);
  }

  /**
   * Returns all share lots for the given stock symbol.
   *
   * @param symbol the stock symbol to filter by
   * @return an immutable list of matching share lots
   * @throws NullPointerException if {@code symbol} is {@code null}
   */
  public List<Share> getShares(String symbol) {
    Objects.requireNonNull(symbol, "'symbol' cannot be null");
    return shares.stream()
        .filter(s -> Objects.equals(s.stock().getSymbol(), symbol))
        .toList();
  }

  /**
   * Replaces the portfolio's share lots.
   *
   * <p>This method is primarily used when restoring a saved portfolio.
   *
   * @param shares the share lots to set
   * @throws NullPointerException if {@code shares} or any share is {@code null}
   */
  public void setShares(List<Share> shares) {
    Objects.requireNonNull(shares, "shares cannot be null");

    List<Share> validatedShares = new ArrayList<>();
    for (Share share : shares) {
      validatedShares.add(Objects.requireNonNull(share, "shares cannot contain null"));
    }

    this.shares = validatedShares;
  }

  /**
   * Returns the recorded portfolio values.
   *
   * @return an immutable map of portfolio values indexed by week
   */
  public Map<Integer, BigDecimal> getValueMap() {
    return Collections.unmodifiableMap(new LinkedHashMap<>(valueMap));
  }

  /**
   * Replaces the historical portfolio value map.
   *
   * <p>This method is primarily used when restoring saved portfolio history.
   *
   * @param valueMap the historical values indexed by week
   * @throws NullPointerException if {@code valueMap}, any week, or any value is {@code null}
   * @throws IllegalArgumentException if a week is less than one or a value is negative
   */
  public void setValueMap(Map<Integer, BigDecimal> valueMap) {
    Objects.requireNonNull(valueMap, "valueMap cannot be null");

    Map<Integer, BigDecimal> validatedValueMap = new TreeMap<>();
    for (Map.Entry<Integer, BigDecimal> entry : valueMap.entrySet()) {
      Objects.requireNonNull(entry.getKey(), "valueMap cannot contain null weeks");
      Objects.requireNonNull(entry.getValue(), "valueMap cannot contain null values");

      if (entry.getKey() < 1) {
        throw new IllegalArgumentException("valueMap cannot contain weeks less than 1");
      }
      if (entry.getValue().compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("valueMap cannot contain negative values");
      }

      validatedValueMap.put(entry.getKey(), entry.getValue());
    }

    this.valueMap = new LinkedHashMap<>(validatedValueMap);
  }

  /**
   * Checks whether the portfolio contains the given share lot.
   *
   * @param share the share lot to check
   * @return {@code true} if the portfolio contains the share
   * @throws NullPointerException if {@code share} is {@code null}
   */
  public boolean contains(Share share) {
    return shares.contains(
      Objects.requireNonNull(share, "'share' cannot be null")
    );
  }

  /**
   * Records the current portfolio value for a week.
   *
   * <p>Zero values are recorded only after the portfolio already has value
   * history, so a full sale can be represented without filling a new portfolio
   * with empty zero entries.
   *
   * @param week the week to record the value for
   * @throws IllegalArgumentException if {@code week} is less than one
   */
  public void addValue(int week) {
    if (week < 1) {
      throw new IllegalArgumentException("week must be greater than zero");
    }

    BigDecimal value = getValue();
    if (value.compareTo(BigDecimal.ZERO) != 0 || !valueMap.isEmpty()) {
      valueMap.put(week, value);
    }
  }

  /**
   * Calculates the current market value of all shares in the portfolio.
   *
   * @return the total current value of the portfolio
   */
  public BigDecimal getValue() {
    return shares.stream()
            .map(share -> new SaleCalculator(share).calculateGross())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /**
   * Returns the highest recorded portfolio value.
   *
   * @return the highest recorded value, or zero if no values are recorded
   */
  public BigDecimal getHighestValue() {
    return valueMap.values().stream().max(BigDecimal::compareTo)
      .orElse(BigDecimal.ZERO);
  }

  /**
   * Returns the lowest recorded portfolio value.
   *
   * @return the lowest recorded value, or zero if no values are recorded
   */
  public BigDecimal getLowestValue() {
    return valueMap.values().stream().min(BigDecimal::compareTo)
      .orElse(BigDecimal.ZERO);
  }

  /**
   * Calculates the percentage change from the player's starting money to current net worth.
   *
   * <p>If the portfolio has no shares or no recorded non-zero values, the method returns zero.
   *
   * @param playerStartingMoney the player's starting money
   * @param playerMoney the player's current cash balance
   * @return the percentage change from starting money to current net worth
   * @throws NullPointerException if {@code playerStartingMoney} or {@code playerMoney}
   *      is {@code null}
   * @throws IllegalArgumentException if {@code playerStartingMoney} is zero
   */
  public BigDecimal getChange(BigDecimal playerStartingMoney, BigDecimal playerMoney) {
    Objects.requireNonNull(playerStartingMoney, "playerStartingMoney cannot be null");
    Objects.requireNonNull(playerMoney, "playerMoney cannot be null");

    if (shares.isEmpty()) {
      return BigDecimal.ZERO;
    }

    List<BigDecimal> values = valueMap
        .values()
        .stream()
        .filter(v -> (v.compareTo(BigDecimal.ZERO) != 0))
        .toList();

    if (values.isEmpty()) {
      return BigDecimal.ZERO;
    }

    return ChangeCalculator.calculatePercentageChange(
      playerStartingMoney,
      getCurrentPortfolioValue(playerMoney)
    );
  }

  /**
   * Calculates the player's current net worth from cash and portfolio value.
   *
   * @param playerMoney the player's current cash balance
   * @return the player's cash plus the current value of all shares in the portfolio
   * @throws NullPointerException if {@code playerMoney} is {@code null}
   */
  public BigDecimal getCurrentPortfolioValue(BigDecimal playerMoney) {
    Objects.requireNonNull(playerMoney, "playerMoney cannot be null");
    BigDecimal total = playerMoney;

    for (Share share : shares) {
      BigDecimal shareValue = share.stock()
          .getSalesPrice()
          .multiply(share.quantity());

      total = total.add(shareValue);
    }

    return total;
  }

  /**
   * Reduces the quantity of an owned share lot.
   *
   * <p>If the full quantity is sold, the share lot is removed. If only part of
   * the quantity is sold, the share lot is replaced with a new share lot containing
   * the remaining quantity.
   *
   * @param share the owned share lot to reduce
   * @param quantityToSell the quantity to remove from the share lot
   * @throws NullPointerException if {@code share} or {@code quantityToSell} is {@code null}
   * @throws IllegalArgumentException if {@code quantityToSell} is not positive or exceeds
   *      the owned quantity
   * @throws IllegalStateException if the share is not owned by the portfolio
   */
  public void reduceShare(Share share, BigDecimal quantityToSell) {
    Objects.requireNonNull(share, "share cannot be null");
    Objects.requireNonNull(quantityToSell, "quantityToSell cannot be null");

    if (quantityToSell.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("quantityToSell must be greater than zero");
    }

    int shareIndex = shares.indexOf(share);

    if (shareIndex == -1) {
      throw new IllegalStateException("Cannot reduce a share that is not owned");
    }

    if (quantityToSell.compareTo(share.quantity()) > 0) {
      throw new IllegalArgumentException("Cannot sell more shares than owned");
    }

    BigDecimal remainingQuantity = share.quantity().subtract(quantityToSell);

    if (remainingQuantity.compareTo(BigDecimal.ZERO) == 0) {
      shares.remove(shareIndex);
      return;
    }

    Share remainingShare = new Share(
            share.stock(),
            remainingQuantity,
            share.purchasePrice()
    );

    shares.set(shareIndex, remainingShare);
  }

  /**
   * Plans a sale for a stock symbol across the portfolio's owned share lots.
   *
   * <p>Shares are allocated in portfolio order, so earlier lots are sold before
   * later lots. The portfolio is not changed by this method.
   *
   * @param symbol the stock symbol to sell
   * @param quantityToSell the quantity to sell
   * @return sale allocations describing which share lots should be reduced
   * @throws NullPointerException if {@code symbol} or {@code quantityToSell} is {@code null}
   * @throws IllegalArgumentException if {@code quantityToSell} is not positive or exceeds
   *      the owned quantity
   */
  public List<SaleAllocation> planSale(String symbol, BigDecimal quantityToSell) {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(quantityToSell, "quantityToSell cannot be null");

    if (quantityToSell.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("quantityToSell must be greater than zero");
    }

    BigDecimal quantity = quantityToSell;
    List<SaleAllocation> allocations = new ArrayList<>();

    for (Share share : getShares(symbol)) {
      BigDecimal quantityFromThisShare = share.quantity().min(quantity);

      SaleAllocation allocation = new SaleAllocation(share, quantityFromThisShare);
      allocations.add(allocation);

      quantity = quantity.subtract(quantityFromThisShare);

      if (quantity.compareTo(BigDecimal.ZERO) == 0) {
        return allocations;
      }
    }
    throw new IllegalArgumentException("Cannot sell more shares than owned");
  }

  /**
   * Applies a planned sale by reducing the allocated share lots.
   *
   * @param allocations the sale allocations to apply
   * @throws NullPointerException if {@code allocations} or any allocation is {@code null}
   * @throws IllegalArgumentException if {@code allocations} is empty or contains a share
   *      not owned by the portfolio
   */
  public void applySale(List<SaleAllocation> allocations) {
    Objects.requireNonNull(allocations, "allocations cannot be null");

    if (allocations.isEmpty()) {
      throw new IllegalArgumentException("allocations cannot be empty");
    }

    for (SaleAllocation allocation : allocations) {
      Objects.requireNonNull(allocation, "allocation cannot be null");

      if (!contains(allocation.share())) {
        throw new IllegalArgumentException("Cannot sell a share that is not owned");
      }
    }

    for (SaleAllocation allocation : allocations) {
      reduceShare(allocation.share(), allocation.quantity());
    }
  }
}
