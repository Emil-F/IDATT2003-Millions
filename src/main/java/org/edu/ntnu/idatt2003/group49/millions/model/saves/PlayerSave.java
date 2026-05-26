package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

/**
 * Immutable data transfer object for saved player state.
 *
 * <p>The save contains the values needed to restore a player and display
 * player information in the load-game view.
 *
 * @param name the saved player name
 * @param startingMoney the amount of money the player started with
 * @param money the player's cash balance at the time of saving
 * @param netWorth the player's total net worth at the time of saving
 */
public record PlayerSave(
    String name,
    BigDecimal startingMoney,
    BigDecimal money,
    BigDecimal netWorth
) {
}
