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

public class PlayerController {
  private final Player player;

  public PlayerController(Player player) {
    this.player = player;
  }

  public Player getPlayer() {
    return player;
  }

  public String getName() {
    return player.getName();
  }

  public BigDecimal getMoney() {
    return player.getMoney();
  }

  public BigDecimal getStartingMoney() {
    return player.getStartingMoney();
  }

  public void addValue(int week) {
    player.getPortfolio().addValue(week);
  }

  public List<Share> getOwnedShares() {
    return player.getPortfolio().getShares();
  }

  public BigDecimal getPortfolioChange() {
    return player.getPortfolio().getChange(player.getStartingMoney(), player.getMoney());
  }

  public BigDecimal getPortfolioValue() {
    return player.getPortfolio().getValue();
  }

  public Map<Integer, BigDecimal> getPortfolioValueMap() {
    return player.getPortfolio().getValueMap();
  }

  public BigDecimal getHighestPortfolioValue() {
    return player.getPortfolio().getHighestValue();
  }

  public BigDecimal getLowestPortfolioValue() {
    return player.getPortfolio().getLowestValue();
  }

  public BigDecimal getSumOfQuantities(String symbol) {
    BigDecimal sumOfQuantites = BigDecimal.ZERO;

    List<Share> shares = player.getPortfolio().getShares(symbol);

    for(Share share : shares) {
      sumOfQuantites = sumOfQuantites.add(share.getQuantity());
    }

    return sumOfQuantites;
  }

  public BigDecimal getNetWorth() {
    return player.getNetWorth();
  }

  public BigDecimal getNetWorthChange() {
    return player.getNetWorthChange();
  }

  public Status getStatus() {
    return player.getStatus();
  }

  public List<Transaction> getTransactions() {
    return player.getTransactionArchive().getAllTransactions();
  }

  public List<Transaction> filterTransactions(String searchText, TransactionFilterValues typeFilter, Integer week) {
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
