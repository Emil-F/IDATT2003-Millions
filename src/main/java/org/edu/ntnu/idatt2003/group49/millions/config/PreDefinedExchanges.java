package org.edu.ntnu.idatt2003.group49.millions.config;

import java.nio.file.Path;
import java.util.Map;

/**
 * Provides predefined exchange CSV files available when starting a new game.
 */
public final class PreDefinedExchanges {
  private PreDefinedExchanges() {
  }

  /**
   * Maps display names for predefined exchanges to their CSV file paths.
   */
  public static final Map<String, Path> FILES = Map.of(
      "S&P 500", Path.of("src/main/resources/exchanges/sp500.csv"),
      "Nasdaq", Path.of("src/main/resources/exchanges/nasdaq.csv")
  );
}
