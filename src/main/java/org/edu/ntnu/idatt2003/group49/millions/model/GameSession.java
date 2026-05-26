package org.edu.ntnu.idatt2003.group49.millions.model;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents the active state of a game session.
 *
 * <p>The session connects a game id with the current player, exchange, and selected stock used
 * by the application during gameplay.</p>
 */
public class GameSession {
  private final UUID gameId;
  private final Player player;
  private final Exchange exchange;
  private Stock selectedStock = new Stock("-", "-", BigDecimal.valueOf(100));

  /**
   * Creates a game session with the given player and exchange.
   *
   * @param gameId the unique id of the game session
   * @param player the player in the session
   * @param exchange the exchange used in the session
   * @throws NullPointerException if gameId, player, or exchange is null
   */
  public GameSession(UUID gameId, Player player, Exchange exchange) {
    this.gameId = Objects.requireNonNull(gameId, "gameId cannot be null");
    this.player = Objects.requireNonNull(player, "player cannot be null");
    this.exchange = Objects.requireNonNull(exchange, "exchange cannot be null");
  }

  /**
   * Returns the unique id of the game session.
   *
   * @return the game session id
   */
  public UUID getGameId() {
    return gameId;
  }

  /**
   * Returns the player in the current session.
   *
   * @return the session player
   */
  public Player getPlayer() {
    return player;
  }

  /**
   * Returns the exchange used in the current session.
   *
   * @return the session exchange
   */
  public Exchange getExchange() {
    return exchange;
  }

  /**
   * Returns the currently selected stock.
   *
   * @return the selected stock
   */
  public Stock getSelectedStock() {
    return selectedStock;
  }

  /**
   * Sets the currently selected stock.
   *
   * @param stock the stock to select
   * @throws NullPointerException if stock is null
   */
  public void setSelectedStock(Stock stock) {
    this.selectedStock = Objects.requireNonNull(stock, "stock cannot be null");
  }
}
