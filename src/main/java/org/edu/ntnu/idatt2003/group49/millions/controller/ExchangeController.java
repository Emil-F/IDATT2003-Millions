package org.edu.ntnu.idatt2003.group49.millions.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;
import org.edu.ntnu.idatt2003.group49.millions.controller.filters.StockFilterValues;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Request;

/**
 * Controller for accessing and updating exchange-related game data.
 *
 * <p>The controller delegates trading and week progression to the {@link Exchange} model,
 * while also providing stock lookup and filtering operations for the view layer.</p>
 */
public class ExchangeController {
  static Logger logger = Logger.getLogger(ExchangeController.class.getName());

  private final Exchange exchange;

  /**
   * Creates an exchange controller for the given exchange.
   *
   * @param exchange the exchange model controlled by this controller
   * @throws NullPointerException if exchange is null
   */
  public ExchangeController(Exchange exchange) {
    this.exchange = Objects.requireNonNull(exchange, "exchange cannot be null");
  }

  /**
   * Advances the exchange to the next week.
   */
  public void advance() {
    exchange.advance();
    logger.info("Advanced to week " + exchange.getWeek());
  }

  /**
   * Returns the stocks in the exchange, indexed by symbol.
   *
   * @return a map of stock symbols to stocks
   */
  public Map<String, Stock> getStockMap() {
    return exchange.getStockMap();
  }

  /**
   * Returns the historical prices for the stock with the given symbol.
   *
   * @param symbol the symbol of the stock
   * @return the historical prices for the stock
   */
  public List<BigDecimal> getStockPrices(String symbol) {
    return exchange.getStock(symbol).getHistoricalPrices();
  }

  /**
   * Returns the stock with the given symbol.
   *
   * @param symbol the symbol of the stock
   * @return the matching stock
   */
  public Stock getStock(String symbol) {
    return exchange.getStock(symbol);
  }

  /**
   * Sends a purchase request to the exchange.
   *
   * @param request the purchase request containing symbol, quantity, and player
   * @throws NullPointerException if request is null
   */
  public void buy(Request request) {
    Objects.requireNonNull(request, "request cannot be null");
    exchange.buy(request.symbol(), request.quantity(), request.player());
  }

  /**
   * Sends a sale request to the exchange.
   *
   * @param request the sale request containing symbol, quantity, and player
   * @throws NullPointerException if request is null
   */
  public void sell(Request request) {
    Objects.requireNonNull(request, "request cannot be null");
    exchange.sell(request.symbol(), request.quantity(), request.player());
  }

  /**
   * Returns the current exchange week.
   *
   * @return the current week
   */
  public int getWeek() {
    return exchange.getWeek();
  }

  /**
   * Returns the stocks with the highest positive latest price changes.
   *
   * @param limit the maximum number of stocks to return
   * @return a list of gaining stocks, or an empty list if limit is not positive
   */
  public List<Stock> getGainers(int limit) {
    if (limit <= 0) {
      return List.of();
    }

    int availableGainers = (int) exchange.getStockMap().values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) > 0)
        .count();

    return exchange.getGainers(Math.min(limit, availableGainers));
  }

  /**
   * Returns the stocks with the lowest negative latest price changes.
   *
   * @param limit the maximum number of stocks to return
   * @return a list of losing stocks, or an empty list if limit is not positive
   */
  public List<Stock> getLosers(int limit) {
    if (limit <= 0) {
      return List.of();
    }

    int availableLosers = (int) exchange.getStockMap().values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) < 0)
        .count();

    return exchange.getLosers(Math.min(limit, availableLosers));
  }

  /**
   * Filters stocks by search text, sector, and price-change category.
   *
   * <p>Null or blank search text and sector values are treated as no filter.
   * A null change filter is treated as showing all stocks.</p>
   *
   * @param searchText the text to match against stock symbol or company name
   * @param sector the sector to match
   * @param changeFilter the price-change filter to apply
   * @return the stocks matching the given filters
   */
  public List<Stock> filterStocks(String searchText, String sector,
                                  StockFilterValues changeFilter) {
    String normalizedSearch = normalizeText(searchText);
    String normalizedSector = normalizeText(sector);

    return exchange.getStockMap().values().stream()
        .filter(stock -> matchesSearch(stock, normalizedSearch))
        .filter(stock -> matchesSector(stock, normalizedSector))
        .filter(stock -> matchesChangeFilter(stock, changeFilter))
        .toList();
  }

  private String normalizeText(String text) {
    if (text == null) {
      return "";
    }

    return text.trim().toLowerCase();
  }

  private boolean matchesSearch(Stock stock, String searchText) {
    return searchText.isEmpty()
        || stock.getSymbol().toLowerCase().contains(searchText)
        || stock.getCompany().toLowerCase().contains(searchText);
  }

  private boolean matchesSector(Stock stock, String sector) {
    return sector.isEmpty()
        || stock.getSector().toLowerCase().equals(sector);
  }

  private boolean matchesChangeFilter(Stock stock, StockFilterValues changeFilter) {
    if (changeFilter == null) {
      return true;
    }

    return switch (changeFilter) {
      case ALL -> true;
      case GAINERS -> stock.getCurrentChange().signum() > 0;
      case LOSERS -> stock.getCurrentChange().signum() < 0;
    };
  }
}

