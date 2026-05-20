package org.edu.ntnu.idatt2003.group49.millions.model;

import javafx.scene.Scene;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;
import java.util.Objects;

public class GameSession {
  private final Player player;
  private final Exchange exchange;
  private Stock selectedStock = new Stock("-", "-", BigDecimal.valueOf(100));

  public GameSession(Player player, Exchange exchange) {
    this.player = Objects.requireNonNull(player, "player cannot be null");
    this.exchange = Objects.requireNonNull(exchange, "exchange cannot be null");
  }

  public Player getPlayer() {
    return player;
  }

  public Exchange getExchange() {
    return exchange;
  }

  public Stock getSelectedStock() {
    return selectedStock;
  }

  public void setSelectedStock(Stock stock) {
    this.selectedStock = stock;
  }
}
