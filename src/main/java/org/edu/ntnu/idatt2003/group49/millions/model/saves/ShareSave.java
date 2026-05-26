package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;

/**
 * Immutable data transfer object for a saved share lot.
 *
 * <p>The save stores the stock symbol instead of a full stock object so the
 * share can be restored by looking up the stock in the loaded exchange.
 *
 * @param symbol the symbol of the stock owned
 * @param quantity the quantity of shares owned
 * @param purchasePrice the purchase price per share
 */
public record ShareSave(
    String symbol,
    BigDecimal quantity,
    BigDecimal purchasePrice
) {
}
