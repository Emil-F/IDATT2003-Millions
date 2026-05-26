package org.edu.ntnu.idatt2003.group49.millions.model.endgame;

import org.edu.ntnu.idatt2003.group49.millions.model.player.Status;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable snapshot of a completed game's final state.
 *
 * <p>The summary is created after the player's portfolio has been liquidated
 * and is intended for end-game presentation and reporting.
 *
 * @param playerName the name of the player
 * @param startingMoney the amount of money the player started with
 * @param finalCash the player's cash after all shares have been sold
 * @param finalNetWorth the player's final net worth after liquidation
 * @param profitLoss the absolute gain or loss compared with starting money
 * @param profitLossPercent the percentage gain or loss compared with starting money
 * @param status the player's final status
 * @param weeksPlayed the exchange week when the game ended
 * @param transactionCount the number of completed transactions
 */
public record GameSummary(
    String playerName,
    BigDecimal startingMoney,
    BigDecimal finalCash,
    BigDecimal finalNetWorth,
    BigDecimal profitLoss,
    BigDecimal profitLossPercent,
    Status status,
    int weeksPlayed,
    int transactionCount
) {
  /**
   * Validates the summary values before the immutable snapshot is created.
   *
   * @throws NullPointerException if any reference component is {@code null}
   * @throws IllegalArgumentException if {@code playerName} is blank,
   *                                  {@code weeksPlayed} is negative, or
   *                                  {@code transactionCount} is negative
   */
  public GameSummary {
    Objects.requireNonNull(playerName, "playerName cannot be null");
    Objects.requireNonNull(startingMoney, "startingMoney cannot be null");
    Objects.requireNonNull(finalCash, "finalCash cannot be null");
    Objects.requireNonNull(finalNetWorth, "finalNetWorth cannot be null");
    Objects.requireNonNull(profitLoss, "profitLoss cannot be null");
    Objects.requireNonNull(profitLossPercent, "profitLossPercent cannot be null");
    Objects.requireNonNull(status, "status cannot be null");

    if (playerName.isBlank()) {
      throw new IllegalArgumentException("playerName cannot be blank");
    }
    if (weeksPlayed < 0) {
      throw new IllegalArgumentException("weeksPlayed cannot be negative");
    }
    if (transactionCount < 0) {
      throw new IllegalArgumentException("transactionCount cannot be negative");
    }
  }
}