package org.edu.ntnu.idatt2003.group49.millions.model.player;

import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Purchase;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Sale;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransactionArchive {
  private final List<Transaction> transactions;

  public TransactionArchive() {
    transactions = new ArrayList<>();
  }

  public boolean add(Transaction transaction) {
    Objects.requireNonNull(transaction, "transaction cannot be null");
    return transactions.add(transaction);
  }

  public boolean isEmpty() {
    return transactions.isEmpty();
  }

  public List<Transaction> getAllTransactions() {
    return List.copyOf(transactions);
  }

  public List<Transaction> getTransactions(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week present in the archive");
    }

    return transactions.stream()
        .filter(t -> t.getWeek() == week)
        .toList();
  }

  public List<Purchase> getPurchases() {
    return transactions.stream()
      .filter(t -> t instanceof Purchase)
      .map(t -> (Purchase) t)
      .toList();
  }

  public List<Purchase> getPurchases(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week present in the archive");
    }

    return transactions.stream()
        .filter(t -> t instanceof Purchase && t.getWeek() == week)
        .map(t -> (Purchase) t)
        .toList();
  }

  public List<Sale> getSales() {
    return transactions.stream()
      .filter(t -> t instanceof Sale)
      .map(t -> (Sale) t)
      .toList();
  }

  public List<Sale> getSales(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week present in the archive");
    }

    return transactions.stream()
        .filter(t -> t instanceof Sale && t.getWeek() == week)
        .map(t -> (Sale) t)
        .toList();
  }

  public int countDistinctWeeks() {
    return transactions.stream()
        .map(Transaction::getWeek)
        .distinct()
        .toList()
        .size();
  }
}
