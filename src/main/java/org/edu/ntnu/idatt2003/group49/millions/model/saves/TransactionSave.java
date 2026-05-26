package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

/**
 * Immutable data transfer object for a saved transaction.
 *
 * <p>The save stores the transaction details needed to recreate purchase and
 * sale transactions when loading a saved game.
 *
 * @param symbol the symbol of the traded stock
 * @param quantity the quantity of shares traded
 * @param purchasePrice the purchase price recorded for the transaction's share
 * @param week the game week when the transaction occurred
 * @param commited whether the transaction had been committed when saved
 * @param type the transaction type, such as buy or sale
 */
public record TransactionSave(
    String symbol,
    BigDecimal quantity,
    BigDecimal purchasePrice,
    int week,
    boolean commited,
    String type
) {
}
