package org.edu.ntnu.idatt2003.group49.millions.view;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.util.Map;

/**
 * Observer interface for components that react to exchange updates.
 *
 * <p>Implementations are notified when the exchange changes its stock data or current week.</p>
 */
public interface ExchangeObserver {

  /**
   * Updates the observer with the latest exchange state.
   *
   * @param stockMap the current stocks, indexed by stock symbol
   * @param week the current game week
   */
  void update(Map<String, Stock> stockMap, int week);
}
