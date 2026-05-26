package org.edu.ntnu.idatt2003.group49.millions.model;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Base class for model objects that notify exchange observers about stock updates.
 *
 * <p>The class manages observer registration and sends updates containing the current
 * stock data and game week.</p>
 */
public abstract class ExchangeSubject {
  List<ExchangeObserver> exchangeObservers;

  /**
   * Creates an exchange subject with no registered observers.
   */
  public ExchangeSubject() {
    exchangeObservers = new ArrayList<>();
  }

  /**
   * Registers an observer to receive exchange updates.
   *
   * @param exchangeObserver the observer to register
   */
  public void addObserver(ExchangeObserver exchangeObserver) {
    exchangeObservers.add(exchangeObserver);
  }


  /**
   * Removes an observer from the registered observers.
   *
   * @param exchangeObserver the observer to remove
   */
  public void removeObserver(ExchangeObserver exchangeObserver) {
    exchangeObservers.remove(exchangeObserver);
  }

  /**
   * Notifies all registered observers about the current exchange state.
   *
   * @param stockMap the current stocks, indexed by stock symbol
   * @param week the current game week
   */
  public void notifyObservers(Map<String, Stock> stockMap, int week) {
    exchangeObservers.forEach(observer -> observer.update(stockMap, week));
  }
}
