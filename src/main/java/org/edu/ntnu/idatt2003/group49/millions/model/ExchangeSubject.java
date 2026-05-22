package org.edu.ntnu.idatt2003.group49.millions.model;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class ExchangeSubject {
  List<ExchangeObserver> exchangeObservers;

  public ExchangeSubject() {
    exchangeObservers = new ArrayList<>();
  }

  public void addObserver(ExchangeObserver exchangeObserver) {
    exchangeObservers.add(exchangeObserver);
  };

  public void removeObserver(ExchangeObserver exchangeObserver) {
    exchangeObservers.remove(exchangeObserver);
  };

  public void notifyObservers(Map<String, Stock> stockMap, int week) {
    exchangeObservers.forEach(observer -> observer.update(stockMap, week));
  };
}
