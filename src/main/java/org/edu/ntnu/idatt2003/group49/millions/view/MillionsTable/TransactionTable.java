package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.TransactionsColumnFactory;

import java.util.List;
import java.util.Objects;

/**
 * Table view for displaying the player's transaction history.
 *
 * <p>The table shows transaction details and updates the provided selection model when a
 * transaction row is clicked.</p>
 */
public class TransactionTable extends MillionsTable<Transaction> {
  private final TransactionsColumnFactory columnFactory;

  /**
   * Creates a transaction table with transaction columns and row selection handling.
   *
   * @param columnFactory the factory used to create transaction table columns
   * @param selectionModel the selection model updated when a transaction row is clicked
   * @throws NullPointerException if columnFactory or selectionModel is null
   */
  public TransactionTable(
      TransactionsColumnFactory columnFactory,
      TableSelectionModel<Transaction> selectionModel) {
    super();

    this.columnFactory = Objects.requireNonNull(columnFactory, "columnFactory cannot be null");
    Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    initializeColumns();

    table.setRowFactory(_ -> {
      TableRow<Transaction> row = new TableRow<>();

      row.setOnMouseClicked(e -> {
        if (!row.isEmpty()) {
          selectionModel.setSelectedItem(row.getItem());
        }
      });

      return row;
    });
  }

  /**
   * Creates the columns used to display transaction history.
   *
   * @return the table columns for transactions
   */
  @Override
  protected List<TableColumn<Transaction, ?>> createColumns() {
    return List.of(
        columnFactory.createWeekColumn(),
        columnFactory.createTypeColumn(),
        columnFactory.createSymbolColumn(),
        columnFactory.createQtyColumn(),
        columnFactory.createPriceColumn(),
        columnFactory.createTotalPriceColumn()
    );
  }
}
