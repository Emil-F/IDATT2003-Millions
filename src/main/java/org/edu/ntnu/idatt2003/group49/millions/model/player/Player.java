package org.edu.ntnu.idatt2003.group49.millions.model.player;

import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a player in the game.
 *
 * <p>The player owns cash, a portfolio, and a transaction archive. Net worth
 * and status are derived from the player's current money, portfolio value,
 * starting money, and trading history.
 */
public class Player {
  private final String name;
  private final BigDecimal startingMoney;
  private BigDecimal money;
  private final Portfolio portfolio;
  private final TransactionArchive transactionArchive;

  /**
   * Creates a player with a name and starting money.
   *
   * @param name the player's name
   * @param startingMoney the player's initial amount of money
   * @throws NullPointerException if {@code name} or {@code startingMoney} is {@code null}
   * @throws IllegalArgumentException if {@code name} is blank or {@code startingMoney}
   *      is not positive
   */
  public Player(String name, BigDecimal startingMoney) {
    this.name = Objects.requireNonNull(name, "name cannot be null");
    if (this.name.isBlank()) {
      throw new IllegalArgumentException("name must have at least one character");
    }
    this.startingMoney = Objects.requireNonNull(startingMoney, "startingMoney cannot be null");
    if (this.startingMoney.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("startingMoney must be greater than zero");
    }
    this.money = startingMoney;
    this.portfolio = new Portfolio();
    this.transactionArchive = new TransactionArchive();
  }

  /**
   * Returns a string representation of the player.
   *
   * @return a string containing the player's name, starting money, and current money
   */
  @Override
  public String toString() {
    return "Player [name=" + name
        + ", startingMoney=" + startingMoney
        + ", money=" + money + "]";
  }

  /**
   * Returns the player's name.
   *
   * @return the player's name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the player's current cash balance.
   *
   * @return the player's current money
   */
  public BigDecimal getMoney() {
    return money;
  }

  /**
   * Sets the player's current cash balance.
   *
   * <p>This method is primarily used when restoring a saved game.
   *
   * @param money the money amount to set
   * @throws NullPointerException if {@code money} is {@code null}
   * @throws IllegalArgumentException if {@code money} is negative
   */
  public void setMoney(BigDecimal money) {
    Objects.requireNonNull(money, "money cannot be null");
    if (money.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("money cannot be negative");
    }
    this.money = money;
  }

  /**
   * Returns the amount of money the player started with.
   *
   * @return the player's starting money
   */
  public BigDecimal getStartingMoney() {
    return startingMoney;
  }

  /**
   * Calculates the player's current status from net worth and trading activity.
   *
   * <p>The status is based on the player's net worth compared with the starting
   * money and the number of distinct weeks in which the player has traded.
   *
   * @return the player's current status
   */
  public Status getStatus() {
    BigDecimal netWorth = getNetWorth();
    int weeksTraded = transactionArchive.countDistinctWeeks();

    BigDecimal investorThreshold = startingMoney.multiply(new BigDecimal("1.20"));
    BigDecimal speculatorThreshold = startingMoney.multiply(new BigDecimal("2.00"));

    if (weeksTraded >= 20
        && netWorth.compareTo(speculatorThreshold) >= 0) {
      return Status.SPECULATOR;
    }

    if (weeksTraded >= 10
        && netWorth.compareTo(investorThreshold) >= 0) {
      return Status.INVESTOR;
    }

    return Status.NOVICE;
  }

  /**
   * Adds money to the player's current cash balance.
   *
   * @param amount the amount of money to add
   * @throws NullPointerException if {@code amount} is {@code null}
   * @throws IllegalArgumentException if {@code amount} is negative
   */
  public void addMoney(BigDecimal amount) {
    Objects.requireNonNull(amount, "amount cannot be null");
    if (amount.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("amount cannot be negative");
    }
    money = money.add(amount);
  }

  /**
   * Withdraws money from the player's current cash balance.
   *
   * @param amount the amount to withdraw
   * @throws NullPointerException if {@code amount} is {@code null}
   * @throws IllegalArgumentException if {@code amount} is negative
   * @throws IllegalStateException if the player has insufficient funds
   */
  public void withdrawMoney(BigDecimal amount) {
    Objects.requireNonNull(amount, "amount cannot be null");
    if (amount.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("amount cannot be negative");
    }

    if (money.compareTo(amount) < 0) {
      throw new IllegalStateException("player does not have enough money to withdraw " + amount);
    }
    money = money.subtract(amount);
  }

  /**
   * Returns the player's portfolio.
   *
   * <p>The returned portfolio is the player's active portfolio and is used by
   * transactions to update owned shares.
   *
   * @return the player's portfolio
   */
  public Portfolio getPortfolio() {
    return portfolio;
  }

  /**
   * Returns the player's transaction archive.
   *
   * <p>The returned archive contains the player's completed transactions.
   *
   * @return the player's transaction archive
   */
  public TransactionArchive getTransactionArchive() {
    return transactionArchive;
  }

  /**
   * Calculates the player's current net worth.
   *
   * <p>Net worth is the player's current cash balance plus the current value of
   * all shares in the portfolio.
   *
   * @return the player's current net worth
   */
  public BigDecimal getNetWorth() {
    return money.add(portfolio.getValue());
  }

  /**
   * Calculates the percentage change in net worth from the starting money.
   *
   * @return the percentage change from starting money to current net worth
   */
  public BigDecimal getNetWorthChange() {
    return ChangeCalculator.calculatePercentageChange(startingMoney, getNetWorth());
  }
}

