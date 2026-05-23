package org.edu.ntnu.idatt2003.group49.millions.controller;

import org.edu.ntnu.idatt2003.group49.millions.controller.filters.StockFilterValues;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Request;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.CSVWriter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ExchangeController {
  static Logger logger = Logger.getLogger(ExchangeController.class.getName());

  private final Exchange exchange;

  public ExchangeController(Exchange exchange) {
    this.exchange = exchange;
  }

  public void advance() {
    exchange.advance();
    logger.info("Advanced to week " + exchange.getWeek());

    CSVWriter.appendStockPricesToFile(Path.of("data/stock_data.csv"), getStockMap());
  }

  public Map<String, Stock> getStockMap() {
    return exchange.getStockMap();
  }

  public List<BigDecimal> getStockPrices(String symbol) {
    return exchange.getStock(symbol).getHistoricalPrices();
  }

  public Stock getStock(String symbol) {
    return exchange.getStock(symbol);
  }

  public void buy(Request request) {
    exchange.buy(request.symbol(), request.quantity(), request.player());
  }

  public void sell(Request request) {
    exchange.sell(request.symbol(), request.quantity(), request.player());
  }

  public int getWeek() {
    return exchange.getWeek();
  }

  public List<Stock> getGainers(int limit) {
    if (limit <= 0) {
      return List.of();
    }

    int availableGainers = (int) exchange.getStockMap().values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) > 0)
        .count();

    return exchange.getGainers(Math.min(limit, availableGainers));
  }

  public List<Stock> getLosers(int limit) {
    if (limit <= 0) {
      return List.of();
    }

    int availableLosers = (int) exchange.getStockMap().values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) < 0)
        .count();

    return exchange.getLosers(Math.min(limit, availableLosers));
  }

  public List<Stock> filterStocks(String searchText, String sector, StockFilterValues changeFilter) {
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

