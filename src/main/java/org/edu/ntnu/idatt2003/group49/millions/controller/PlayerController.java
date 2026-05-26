package org.edu.ntnu.idatt2003.group49.millions.controller;

import org.edu.ntnu.idatt2003.group49.millions.controller.filters.TransactionFilterValues;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Status;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Purchase;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Sale;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Controller for exposing player-related data to the view layer.
 *
 * <p>The controller delegates to the player model, portfolio, and transaction archive,
 * and provides filtering operations used by player-facing views.</p>
 */
public record PlayerController(Player player) {
  /**
   * Creates a player controller for the given player.
   *
   * @param player the player model controlled by this controller
   * @throws NullPointerException if player is null
   */
  public PlayerController(Player player) {
    this.player = Objects.requireNonNull(player, "player cannot be null");
  }

  /**
   * Returns the player model used by this controller.
   *
   * @return the player
   */
  @Override
  public Player player() {
    return player;
  }

  /**
   * Returns the player's name.
   *
   * @return the player name
   */
  public String getName() {
    return player.getName();
  }

  /**
   * Returns the player's current cash balance.
   *
   * @return the current cash balance
   */
  public BigDecimal getMoney() {
    return player.getMoney();
  }

  /**
   * Returns the player's starting cash balance.
   *
   * @return the starting cash balance
   */
  public BigDecimal getStartingMoney() {
    return player.getStartingMoney();
  }

  /**
   * Records the portfolio value for the given week.
   *
   * @param week the week to record the portfolio value for
   */
  public void addValue(int week) {
    player.getPortfolio().addValue(week);
  }

  /**
   * Returns the shares currently owned by the player.
   *
   * @return the owned shares
   */
  public List<Share> getOwnedShares() {
    return player.getPortfolio().getShares();
  }

  /**
   * Returns the percentage change of the player's portfolio value.
   *
   * @return the portfolio value change as a percentage
   */
  public BigDecimal getPortfolioChange() {
    return player.getPortfolio().getChange(player.getStartingMoney(), player.getMoney());
  }

  /**
   * Returns the current value of the player's portfolio.
   *
   * @return the portfolio value
   */
  public BigDecimal getPortfolioValue() {
    return player.getPortfolio().getValue();
  }

  /**
   * Returns the recorded portfolio values by week.
   *
   * @return a map of weeks to recorded portfolio values
   */
  public Map<Integer, BigDecimal> getPortfolioValueMap() {
    return player.getPortfolio().getValueMap();
  }

  /**
   * Returns the highest recorded portfolio value.
   *
   * @return the highest portfolio value
   */
  public BigDecimal getHighestPortfolioValue() {
    return player.getPortfolio().getHighestValue();
  }

  /**
   * Returns the lowest recorded portfolio value.
   *
   * @return the lowest portfolio value
   */
  public BigDecimal getLowestPortfolioValue() {
    return player.getPortfolio().getLowestValue();
  }

  /**
   * Returns the total quantity owned for the stock with the given symbol.
   *
   * @param symbol the stock symbol to total quantities for
   * @return the total owned quantity for the stock
   */
  public BigDecimal getSumOfQuantities(String symbol) {
    BigDecimal sumOfQuantities = BigDecimal.ZERO;

    List<Share> shares = player.getPortfolio().getShares(symbol);

    for (Share share : shares) {
      sumOfQuantities = sumOfQuantities.add(share.getQuantity());
    }

    return sumOfQuantities;
  }

  /**
   * Returns the player's current net worth.
   *
   * @return the net worth
   */
  public BigDecimal getNetWorth() {
    return player.getNetWorth();
  }

  /**
   * Returns the percentage change in the player's net worth.
   *
   * @return the net worth change as a percentage
   */
  public BigDecimal getNetWorthChange() {
    return player.getNetWorthChange();
  }

  /**
   * Returns the player's current status.
   *
   * @return the player status
   */
  public Status getStatus() {
    return player.getStatus();
  }

  /**
   * Returns all transactions recorded for the player.
   *
   * @return the player's transaction history
   */
  public List<Transaction> getTransactions() {
    return player.getTransactionArchive().getAllTransactions();
  }

  /**
   * Filters the player's transactions by search text, transaction type, and week.
   *
   * <p>Null search text, type filter, or week values are treated as no filter for that field.</p>
   *
   * @param searchText text to match against stock symbol or company name
   * @param typeFilter the transaction type filter to apply
   * @param week       the week to filter by
   * @return transactions matching the given filters
   */
  public List<Transaction> filterTransactions(String searchText,
                                              TransactionFilterValues typeFilter, Integer week) {
    String normalizedSearch = normalizeText(searchText);

    return player.getTransactionArchive().getAllTransactions().stream()
      .filter(transaction -> matchesSearch(transaction, normalizedSearch))
      .filter(transaction -> matchesTypeFilter(transaction, typeFilter))
      .filter(transaction -> matchesWeek(transaction, week))
      .toList();
  }

  private String normalizeText(String text) {
    if (text == null) {
      return "";
    }

    return text.trim().toLowerCase();
  }

  private boolean matchesSearch(Transaction transaction, String searchText) {
    return searchText.isEmpty()
        || transaction.getShare().getStock().getSymbol().toLowerCase().contains(searchText)
        || transaction.getShare().getStock().getCompany().toLowerCase().contains(searchText);
  }

  private boolean matchesTypeFilter(Transaction transaction, TransactionFilterValues typeFilter) {
    if (typeFilter == null) {
      return true;
    }

    return switch (typeFilter) {
      case ALL -> true;
      case PURCHASES -> transaction instanceof Purchase;
      case SALES -> transaction instanceof Sale;
    };
  }

  private boolean matchesWeek(Transaction transaction, Integer week) {
    return week == null || transaction.getWeek() == week;
  }
}
