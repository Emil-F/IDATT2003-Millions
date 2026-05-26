package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.math.BigDecimal;

/**
 * Factory for creating table columns that display transaction history.
 *
 * <p>The created columns show transaction week, type, stock symbol, quantity, price,
 * and total transaction value.</p>
 */
public class TransactionsColumnFactory extends TableColumnFactory {

  /**
   * Creates a transaction column factory.
   */
  public TransactionsColumnFactory() {
  }

  /**
   * Creates a column showing the week when each transaction was made.
   *
   * @return a table column displaying transaction weeks
   */
  public TableColumn<Transaction, Number> createWeekColumn() {
    TableColumn<Transaction, Number> weekCol = createTableColumn(
        new TableColumn<>("Week"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
        }
    );

    weekCol.setCellValueFactory(cellData ->
        new SimpleIntegerProperty(cellData.getValue().getWeek())
    );

    return weekCol;
  }

  /**
   * Creates a column showing the transaction type.
   *
   * @return a table column displaying transaction types
   */
  public TableColumn<Transaction, String> createTypeColumn() {
    TableColumn<Transaction, String> typeCol = createTableColumn(
        new TableColumn<>("Type"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
        }
    );

    typeCol.setCellValueFactory(cellData ->
        new SimpleStringProperty(cellData.getValue().getTransactionType())
    );

    return typeCol;
  }

  /**
   * Creates a column showing the stock symbol for each transaction.
   *
   * @return a table column displaying stock symbols
   */
  public TableColumn<Transaction, String> createSymbolColumn() {
    TableColumn<Transaction, String> symbolCol = createTableColumn(
        new TableColumn<>("Symbol"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
        }
    );

    symbolCol.setCellValueFactory(cellData ->
        new SimpleStringProperty(cellData.getValue().getShare().getStock().getSymbol())
    );

    return symbolCol;
  }

  /**
   * Creates a column showing the quantity involved in each transaction.
   *
   * @return a table column displaying transaction quantities
   */
  public TableColumn<Transaction, BigDecimal> createQTYColumn() {
    TableColumn<Transaction, BigDecimal> qtyCol = createTableColumn(
        new TableColumn<>("QTY"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
        }
    );

    qtyCol.setCellValueFactory(cellData ->
        new SimpleObjectProperty<>(cellData.getValue().getShare().getQuantity())
    );

    return qtyCol;
  }

  /**
   * Creates a column showing the share price used in each transaction.
   *
   * @return a table column displaying transaction prices
   */
  public TableColumn<Transaction, BigDecimal> createPriceColumn() {
    TableColumn<Transaction, BigDecimal> priceCol = createTableColumn(
        new TableColumn<>("Price"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
          cell.setText("$" + ViewUtils.formatNumber(value));
        }
    );

    priceCol.setCellValueFactory(cellData ->
        new SimpleObjectProperty<>(cellData.getValue().getShare().getPurchasePrice())
    );

    return priceCol;
  }

  /**
   * Creates a column showing the total value of each transaction.
   *
   * @return a table column displaying total transaction values
   */
  public TableColumn<Transaction, BigDecimal> createTotalPriceColumn() {
    TableColumn<Transaction, BigDecimal> totalPriceCol = createTableColumn(
        new TableColumn<>("Total"),
        (transaction, value) -> {
        },
        (cell, transaction, value) -> {
          cell.setText("$" + value);
        }
    );

    totalPriceCol.setCellValueFactory(cellData ->
        new SimpleObjectProperty<>(cellData.getValue().getCalculator().calculateTotal())
    );

    return totalPriceCol;
  }

}
