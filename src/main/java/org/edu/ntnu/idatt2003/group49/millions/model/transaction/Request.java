package org.edu.ntnu.idatt2003.group49.millions.model.transaction;

import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;

/**
 * Immutable request object for a buy or sell operation.
 *
 * <p>The request carries the stock symbol, quantity, and player from the user
 * interface to the exchange controller.
 *
 * @param symbol the symbol of the stock to buy or sell
 * @param quantity the quantity of shares to buy or sell
 * @param player the player making the request
 */
public record Request(String symbol, BigDecimal quantity, Player player) {}
