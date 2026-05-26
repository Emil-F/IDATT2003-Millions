package org.edu.ntnu.idatt2003.group49.millions.model.exchange;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import org.edu.ntnu.idatt2003.group49.millions.model.ExchangeSubject;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.SaleAllocation;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.TransactionFactory;

/**
 * Represents a stock exchange in the game.
 *
 * <p>The exchange stores available stocks, handles buy and sell transactions,
 * advances weekly stock prices, and notifies observers when exchange state changes.
 */
public class Exchange extends ExchangeSubject {

  private final String name;
  private int week = 1;
  private final Map<String, Stock> stockMap;
  private final Random random;
  private final TransactionFactory transactionFactory;

  /**
   * Creates an exchange with the default transaction factory.
   *
   * @param name the exchange name
   * @param stocks the stocks listed on the exchange
   * @throws NullPointerException if {@code name}, {@code stocks}, or any stock is {@code null}
   * @throws IllegalArgumentException if {@code name} is blank, {@code stocks} is empty,
   *                                  or duplicate stock symbols are provided
   */
  public Exchange(String name, List<Stock> stocks) {
    this(name, stocks, new TransactionFactory());
  }

  /**
   * Creates an exchange with an explicit transaction factory.
   *
   * @param name the exchange name
   * @param stocks the stocks listed on the exchange
   * @param transactionFactory the factory used to create transactions
   * @throws NullPointerException if any required argument is {@code null}
   * @throws IllegalArgumentException if the exchange name or stock list is invalid
   */
  public Exchange(String name, List<Stock> stocks, TransactionFactory transactionFactory) {
    this.name = Objects.requireNonNull(name, "name cannot be null");
    if (name.isBlank()) {
      throw new IllegalArgumentException("name cannot be blank");
    }

    Objects.requireNonNull(stocks, "stocks cannot be null");
    if (stocks.isEmpty()) {
      throw new IllegalArgumentException("stocks cannot be empty");
    }

    this.transactionFactory = Objects.requireNonNull(
            transactionFactory,
            "transactionFactory cannot be null"
    );

    this.stockMap = new LinkedHashMap<>();
    for (Stock stock : stocks) {
      Objects.requireNonNull(stock, "stocks cannot contain null");

      Stock previousStock = stockMap.put(stock.getSymbol(), stock);
      if (previousStock != null) {
        throw new IllegalArgumentException(
            "stocks cannot contain duplicate symbol: " + stock.getSymbol()
        );
      }
    }
    this.random = new Random();
  }

  /**
   * Returns the name of the exchange.
   *
   * @return the exchange name
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the current week of the exchange.
   *
   * @return the current exchange week
   */
  public int getWeek() {
    return week;
  }

  /**
   * Sets the current exchange week, mainly when restoring saved games.
   *
   * @param week the week to set
   * @throws IllegalArgumentException if {@code week} is less than 1
   */
  public void setWeek(int week) {
    if (week < 1) {
      throw new IllegalArgumentException("week must be greater than zero");
    }
    this.week = week;
  }

  /**
   * Returns the stocks listed on the exchange, indexed by symbol.
   *
   * @return an unmodifiable map of stock symbols to stocks
   */
  public Map<String, Stock> getStockMap() {
    return Collections.unmodifiableMap(stockMap);
  }

  /**
   * Checks whether a stock symbol exists on the exchange.
   *
   * @param symbol the stock symbol to check
   * @return {@code true} if the symbol exists
   * @throws NullPointerException if {@code symbol} is {@code null}
   */
  public boolean hasStock(String symbol) {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    return stockMap.containsKey(symbol);
  }

  /**
   * Returns the stock with the given symbol.
   *
   * @param symbol the stock symbol to look up
   * @return the stock with the given symbol, or {@code null} if no stock exists
   * @throws NullPointerException if {@code symbol} is {@code null}
   */
  public Stock getStock(String symbol) {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    return stockMap.get(symbol);
  }

  /**
   * Finds stocks whose symbol or company name contains the search term.
   *
   * @param searchTerm the text to search for
   * @return a list of matching stocks
   * @throws NullPointerException if {@code searchTerm} is {@code null}
   */
  public List<Stock> findStocks(String searchTerm) {
    Objects.requireNonNull(searchTerm, "searchTerm cannot be null");
    String lowerCaseSearch = searchTerm.toLowerCase();

    return stockMap.values().stream().filter(stock ->
        stock.getSymbol().toLowerCase().contains(lowerCaseSearch)
          || stock.getCompany().toLowerCase().contains(lowerCaseSearch)).toList();
  }

  /**
   * Buys a quantity of the stock with the given symbol for a player.
   *
   * @param symbol the symbol of the stock to buy
   * @param quantity the quantity to buy
   * @param player the player making the purchase
   * @return the committed purchase transaction
   * @throws NullPointerException if any argument is {@code null}
   * @throws IllegalArgumentException if the stock does not exist or quantity is not positive
   * @throws IllegalStateException if the player cannot afford the purchase
   */
  public Transaction buy(String symbol, BigDecimal quantity, Player player) {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(quantity, "quantity cannot be null");
    Objects.requireNonNull(player, "player cannot be null");
    if (!hasStock(symbol)) {
      throw new IllegalArgumentException("Cannot buy a share of '" + symbol
          + "' because it does not exist within the exchange");
    }
    if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Cannot buy a share of '" + symbol
          + "' because 'quantity' is negative or zero");
    }

    Stock stock = getStock(symbol);
    Transaction purchase  = transactionFactory.createPurchase(stock, quantity, getWeek());
    purchase.commit(player);
    notifyObservers(stockMap, week);

    return purchase;
  }

  /**
   * Sells part or all of a specific owned share lot.
   *
   * <p>This method only sells from the provided {@link Share}. Use
   * {@link #sell(String, BigDecimal, Player)} when the sale should be planned
   * across the player's total holding for a stock symbol.
   *
   * @param ownedShare the owned share lot to sell from
   * @param quantityToSell the quantity to sell
   * @param player the player selling the share
   * @return the committed sale transaction
   * @throws NullPointerException if any argument is {@code null}
   * @throws IllegalStateException if the player does not own the share
   * @throws IllegalArgumentException if the quantity is not positive or exceeds the owned quantity
   */
  public Transaction sell(Share ownedShare, BigDecimal quantityToSell, Player player) {
    Objects.requireNonNull(ownedShare, "ownedShare cannot be null");
    Objects.requireNonNull(quantityToSell, "quantityToSell cannot be null");
    Objects.requireNonNull(player, "player cannot be null");
    if (!player.getPortfolio().contains(ownedShare)) {
      throw new IllegalStateException("player cannot sell a share they do not own.");
    }
    if (quantityToSell.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("quantityToSell must be greater than zero");
    }
    if (quantityToSell.compareTo(ownedShare.quantity()) > 0) {
      throw new IllegalArgumentException("Cannot sell more shares than are owned");
    }

    Transaction sale = transactionFactory.createSale(ownedShare, quantityToSell, getWeek());
    sale.commit(player);
    return sale;
  }

  /**
   * Sells a quantity of a stock from the player's total holding.
   *
   * <p>The sale is planned by stock symbol and may be allocated across multiple
   * owned share lots. Use {@link #sell(Share, BigDecimal, Player)} when selling
   * from one specific share lot.
   *
   * @param symbol the symbol of the stock to sell
   * @param quantityToSell the quantity to sell
   * @param player the player making the sale
   * @return the committed sale transaction
   * @throws NullPointerException if any argument is {@code null}
   * @throws IllegalArgumentException if the stock does not exist or the quantity is not positive
   * @throws IllegalStateException if the player does not own enough shares to complete the sale
   */
  public Transaction sell(String symbol, BigDecimal quantityToSell, Player player) {
    Objects.requireNonNull(symbol, "symbol cannot be null");
    Objects.requireNonNull(quantityToSell, "quantityToSell cannot be null");
    Objects.requireNonNull(player, "player cannot be null");

    if (!hasStock(symbol)) {
      throw new IllegalArgumentException("Cannot sell a share that does not exist");
    }

    if (quantityToSell.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("quantityToSell must be greater than zero");
    }

    List<SaleAllocation> allocations = player.getPortfolio().planSale(symbol, quantityToSell);

    Transaction sale = transactionFactory.createAggregatedSale(allocations, quantityToSell,
        getWeek());
    sale.commit(player);
    notifyObservers(stockMap, week);

    return sale;
  }

  /**
   * Advances the exchange by one week and updates all stock prices.
   */
  public void advance() {

    double maxPercentage = 0.11;

    stockMap.forEach((symbol, stock) -> {
      int change = random.nextInt(2); // Returns 0 or 1; 0 being negative change and
      // 1 being positive change
      if (change == 0) {
        stock.addNewSalesPrice(stock.getSalesPrice()
            .subtract(stock.getSalesPrice()
              .multiply(BigDecimal.valueOf(random.nextDouble(maxPercentage)))
              .setScale(2, RoundingMode.HALF_UP)));
      } else {
        stock.addNewSalesPrice(stock.getSalesPrice()
            .add(stock.getSalesPrice().multiply(BigDecimal
                .valueOf(random.nextDouble(maxPercentage)))
              .setScale(2, RoundingMode.HALF_UP)));
      }
    });
    week++;
    notifyObservers(stockMap, week);
  }

  /**
   * Returns the stocks with the largest positive price changes.
   *
   * @param limit the maximum number of gainers to return
   * @return a list of gaining stocks, sorted by highest recent percentage change first
   * @throws IllegalArgumentException if {@code limit} is negative or greater than
   *                                  the number of available gainers
   */
  public List<Stock> getGainers(int limit) {
    if (limit < 0) {
      throw new IllegalArgumentException("limit cannot be negative");
    }

    List<Stock> gainerList = stockMap.values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) > 0)
        .sorted(Comparator.comparing(
            (Stock stock) -> stock.getChangeInWeekRange(2)
        ).reversed())
        .limit(limit)
        .toList();

    if (limit > gainerList.size()) {
      throw new IllegalArgumentException("limit cannot be greater than gainerList size");
    }

    return gainerList;
  }

  /**
   * Returns the stocks with the largest negative price changes.
   *
   * @param limit the maximum number of losers to return
   * @return a list of losing stocks, sorted by lowest recent percentage change first
   * @throws IllegalArgumentException if {@code limit} is negative or greater than
   *                                  the number of available losers
   */
  public List<Stock> getLosers(int limit) {
    if (limit < 0) {
      throw new IllegalArgumentException("limit cannot be negative");
    }

    List<Stock> loserList = stockMap.values().stream()
        .filter(stock -> stock.getLatestPriceChange().compareTo(BigDecimal.ZERO) < 0)
        .sorted(Comparator.comparing(
            (Stock stock) -> stock.getChangeInWeekRange(2)
        ))
        .limit(limit)
        .toList();

    if (limit > loserList.size()) {
      throw new IllegalArgumentException("limit cannot be greater than loserList size");
    }

    return loserList;
  }
}
