package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.util.UUID;

/**
 * Immutable data transfer object for a saved game.
 *
 * <p>The save contains metadata about the save file and the serialized state
 * needed to restore the player, portfolio, transaction archive, stock data path,
 * and current game week.
 *
 * @param saveId the unique identifier for the save
 * @param timestamp the time the save was created
 * @param stockDataPath the path to the stock data used by the saved game
 * @param saveVersion the save file format version
 * @param currentWeek the exchange week at the time of saving
 * @param player the saved player state
 * @param portfolio the saved portfolio state
 * @param transactionArchive the saved transaction archive state
 */
public record GameSave(
    UUID saveId,
    String timestamp,
    String stockDataPath,
    int saveVersion,
    int currentWeek,
    PlayerSave player,
    PortfolioSave portfolio,
    TransactionArchiveSave transactionArchive
) {
}
