package org.edu.ntnu.idatt2003.group49.millions.model.transaction;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.TransactionCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Represents a sale transaction.
 *
 * <p>When committed, the sale reduces the player's portfolio according to the
 * sale allocations, adds the calculated sale payout to the player's money,
 * stores the transaction in the player's archive, and marks the transaction as
 * committed.
 */
public class Sale extends Transaction {

  private final List<SaleAllocation> allocations;

  /**
   * Creates a sale transaction for selling the full quantity of one share lot.
   *
   * @param share the share lot being sold
   * @param week the game week when the sale is created
   * @param calculator the calculator used to calculate sale values
   * @throws NullPointerException if {@code share} or {@code calculator} is {@code null}
   * @throws IllegalArgumentException if {@code week} is negative
   */
  public Sale(Share share, int week, TransactionCalculator calculator) {
    this(share, week, calculator, List.of(new SaleAllocation(share, share.getQuantity())));
  }

  /**
   * Creates a sale transaction with explicit sale allocations.
   *
   * <p>This constructor is used when a sale is allocated across one or more owned
   * share lots.
   *
   * @param share the share representing the sold quantity
   * @param week the game week when the sale is created
   * @param calculator the calculator used to calculate sale values
   * @param allocations the share lots and quantities that should be reduced when committed
   * @throws NullPointerException if {@code share}, {@code calculator}, {@code allocations},
   *                              or any allocation is {@code null}
   * @throws IllegalArgumentException if {@code week} is negative or {@code allocations} is empty
   */
  public Sale(Share share, int week, TransactionCalculator calculator,
              List<SaleAllocation> allocations) {
    super(share, week, calculator);

    Objects.requireNonNull(allocations, "allocations cannot be null");
    if (allocations.isEmpty()) {
      throw new IllegalArgumentException("allocations cannot be empty");
    }

    this.allocations = List.copyOf(allocations);
  }

  /**
   * Commits the sale for the given player.
   *
   * <p>A committed sale reduces the player's portfolio according to the sale
   * allocations, adds the calculated sale total to the player's cash balance,
   * and stores the transaction in the player's transaction archive.
   *
   * @param player the player making the sale
   * @throws NullPointerException if {@code player} is {@code null}
   * @throws IllegalStateException if the transaction is already committed
   * @throws IllegalArgumentException if the sale allocations cannot be applied
   *      to the player's portfolio
   */
  @Override
  public void commit(Player player) {
    Objects.requireNonNull(player, "player cannot be null");

    if (commited) {
      throw new IllegalArgumentException("Transaction already committed");
    }

    BigDecimal totalCost = getCalculator().calculateTotal();

    player.getPortfolio().applySale(allocations);
    player.addMoney(totalCost);
    player.getTransactionArchive().add(this);
    commited = true;
  }

  /**
   * Returns the display type for this transaction.
   *
   * @return {@code "Sell"}
   */
  @Override
  public String getTransactionType() {
    return "Sell";
  }
}
