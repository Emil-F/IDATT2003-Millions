package org.edu.ntnu.idatt2003.group49.millions.controller.filters;

/**
 * Defines stock filter options based on price change.
 */
public enum StockFilterValues {
  /**
   * Shows all stocks regardless of price change.
   */
  ALL,

  /**
   * Shows stocks with a positive price change.
   */
  GAINERS,

  /**
   * Shows stocks with a negative price change.
   */
  LOSERS
}
