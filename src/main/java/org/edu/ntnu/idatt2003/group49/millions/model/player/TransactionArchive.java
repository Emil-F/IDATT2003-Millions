package org.edu.ntnu.idatt2003.group49.millions.model.player;

import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Purchase;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Sale;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Stores a player's completed transactions.
 *
 * <p>The archive keeps transactions in insertion order and provides filtered
 * access by week and transaction type.
 */
public class TransactionArchive {
  private final List<Transaction> transactions;

  /**
   * Creates an empty transaction archive.
   */
  public TransactionArchive() {
    transactions = new ArrayList<>();
  }

  /**
   * Adds a transaction to the archive.
   *
   * @param transaction the transaction to add
   * @return {@code true} if the transaction was added
   * @throws NullPointerException if {@code transaction} is {@code null}
   */
  public boolean add(Transaction transaction) {
    Objects.requireNonNull(transaction, "transaction cannot be null");
    return transactions.add(transaction);
  }

  /**
   * Checks whether the archive contains no transactions.
   *
   * @return {@code true} if the archive is empty
   */
  public boolean isEmpty() {
    return transactions.isEmpty();
  }

  /**
   * Returns all transactions in the archive.
   *
   * @return an immutable list of all archived transactions
   */
  public List<Transaction> getAllTransactions() {
    return List.copyOf(transactions);
  }

  /**
   * Returns all transactions completed in the given week.
   *
   * @param week the week to search
   * @return transactions completed in the given week
   * @throws IllegalArgumentException if {@code week} is negative, or if no
   *                                  transactions exist for the given week
   */
  public List<Transaction> getTransactions(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week present"
          + " in the archive");
    }

    return transactions.stream()
        .filter(t -> t.getWeek() == week)
        .toList();
  }

  /**
   * Returns purchase transactions completed in the given week.
   *
   * @param week the week to search
   * @return purchases completed in the given week
   * @throws IllegalArgumentException if {@code week} is negative, or if no
   *                                  transactions exist for the given week
   */
  public List<Purchase> getPurchases(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week "
          + "present in the archive");
    }

    return transactions.stream()
        .filter(t -> t instanceof Purchase && t.getWeek() == week)
        .map(t -> (Purchase) t)
        .toList();
  }

  /**
   * Returns sale transactions completed in the given week.
   *
   * @param week the week to search
   * @return sales completed in the given week
   * @throws IllegalArgumentException if {@code week} is negative, or if no
   *                                  transactions exist for the given week
   */
  public List<Sale> getSales(int week) {
    if (week < 0) {
      throw new IllegalArgumentException("week number cannot be negative");
    }
    if (transactions.stream().noneMatch(t -> t.getWeek() == week)) {
      throw new IllegalArgumentException("no transactions in the given week present"
          + " in the archive");
    }

    return transactions.stream()
        .filter(t -> t instanceof Sale && t.getWeek() == week)
        .map(t -> (Sale) t)
        .toList();
  }

  /**
   * Counts the number of distinct weeks with completed transactions.
   *
   * @return the number of weeks represented in the archive
   */
  public int countDistinctWeeks() {
    return transactions.stream()
        .map(Transaction::getWeek)
        .distinct()
        .toList()
        .size();
  }
}
