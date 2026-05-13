package org.edu.ntnu.idatt2003.group49.millions.model;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.PlayerObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.StockObserver;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class PlayerSubject {
  List<PlayerObserver> playerObservers;

  public PlayerSubject() {
    playerObservers = new ArrayList<>();
  }

  public void addObserver(PlayerObserver observer) {
    this.playerObservers.add(observer);
  };

  public void removeObserver(PlayerObserver observer) {
    this.playerObservers.remove(observer);
  };

  public void notifyObservers(BigDecimal money) {
    playerObservers.forEach(observer -> observer.update(money));
  };
}
