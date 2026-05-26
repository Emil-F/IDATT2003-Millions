package org.edu.ntnu.idatt2003.group49.millions.model.transaction;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.TransactionCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a purchase transaction.
 *
 * <p>When committed, the purchase withdraws the calculated total cost from the
 * player, adds the purchased share to the player's portfolio, stores the
 * transaction in the player's archive, and marks the transaction as committed.
 */
public class Purchase extends Transaction {

  /**
   * Creates a purchase transaction.
   *
   * @param share the share being purchased
   * @param week the game week when the purchase is created
   * @param calculator the calculator used to calculate purchase values
   * @throws NullPointerException if {@code share} or {@code calculator} is {@code null}
   * @throws IllegalArgumentException if {@code week} is negative
   */
  public Purchase(Share share, int week, TransactionCalculator calculator) {
    super(share, week, calculator);
  }

  /**
   * Commits the purchase for the given player.
   *
   * <p>A committed purchase withdraws the purchase total from the player's cash,
   * adds the purchased share to the player's portfolio, and stores the transaction
   * in the player's transaction archive.
   *
   * @param player the player making the purchase
   * @throws NullPointerException if {@code player} is {@code null}
   * @throws IllegalStateException if the transaction is already committed or the player
   *                               has insufficient funds
   */
  @Override
  public void commit(Player player) {
    Objects.requireNonNull(player, "player cannot be null");

    if (commited) {
      throw new IllegalStateException("Transaction already committed");
    }
    if (player.getMoney().compareTo(getCalculator().calculateTotal()) < 0) {
      throw new IllegalStateException("player '" + player.getName() + "' has "
          + "insufficient funds to make this purchase");
    }

    BigDecimal totalCost = getCalculator().calculateTotal();

    player.withdrawMoney(totalCost);
    player.getPortfolio().addShare(getShare());
    player.getTransactionArchive().add(this);
    commited = true;
  }

  /**
   * Returns the display type for this transaction.
   *
   * @return {@code "Buy"}
   */
  @Override
  public String getTransactionType() {
    return "Buy";
  }
}
