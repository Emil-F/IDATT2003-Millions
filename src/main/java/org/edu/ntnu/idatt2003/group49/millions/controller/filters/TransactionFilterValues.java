package org.edu.ntnu.idatt2003.group49.millions.controller.filters;

/**
 * Defines transaction filter options based on transaction type.
 */
public enum TransactionFilterValues {
  /**
   * Shows all transactions regardless of type.
   */
  ALL,

  /**
   * Shows purchase transactions.
   */
  PURCHASES,

  /**
   * Shows sale transactions.
   */
  SALES
}
