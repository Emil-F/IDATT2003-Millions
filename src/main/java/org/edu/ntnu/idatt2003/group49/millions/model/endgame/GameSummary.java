package org.edu.ntnu.idatt2003.group49.millions.model.endgame;

import org.edu.ntnu.idatt2003.group49.millions.model.player.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable snapshot of the final state of a completed game.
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
}