package org.edu.ntnu.idatt2003.group49.millions.model.transaction;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.TransactionCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.util.Objects;

/**
 * Abstract base class for transactions involving a share in the game.
 *
 * <p>The class stores data common to all transaction types, while subclasses define how the
 * transaction affects a player when it is committed.</p>
 */
public abstract class Transaction {
  private final Share share;
  private final int week;
  private final TransactionCalculator calculator;
  protected boolean commited;

  /**
   * Creates a transaction with the given share, week, and calculator.
   *
   * @param share the share involved in the transaction
   * @param week the game week when the transaction was created
   * @param calculator the calculator used for transaction-related calculations
   * @throws NullPointerException if share or calculator is null
   * @throws IllegalArgumentException if week is negative
   */
  protected Transaction(Share share, int week, TransactionCalculator calculator) {
    if (week < 0) {
      throw new IllegalArgumentException("Week cannot be negative");
    }
    this.share      = Objects.requireNonNull(share, "share cannot be null");
    this.week       = week;
    this.calculator = Objects.requireNonNull(calculator, "calculator cannot be null");
    this.commited   = false;
  }

  /**
   * Returns a text representation of the transaction.
   *
   * @return a string containing the stock company, quantity, and week
   */
  @Override
  public String toString() {
    return "Transaction [stock="
        + share.getStock().getCompany()
        + ", quantity=" + share.getQuantity()
        + ", week=" + week + "]";
  }

  /**
   * Returns the share involved in the transaction.
   *
   * @return the transaction share
   */
  public Share getShare() {
    return share;
  }

  /**
   * Returns the game week when the transaction was created.
   *
   * @return the transaction week
   */
  public int getWeek() {
    return week;
  }

  /**
   * Returns the calculator used by this transaction.
   *
   * @return the transaction calculator
   */
  public TransactionCalculator getCalculator() {
    return calculator;
  }

  /**
   * Returns whether the transaction has already been committed.
   *
   * @return true if the transaction has been committed, false otherwise
   */
  public boolean isCommitted() {
    return commited;
  }

  /**
   * Applies the transaction to the given player.
   *
   * @param player the player affected by the transaction
   * @throws RuntimeException if the transaction cannot be committed
   */
  public abstract void commit(Player player);

  /**
   * Returns the transaction type used when categorizing or saving transactions.
   *
   * @return the transaction type
   */
  public abstract String getTransactionType();
}
