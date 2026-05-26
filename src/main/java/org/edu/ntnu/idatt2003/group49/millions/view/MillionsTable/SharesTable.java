package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.*;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.SharesColumnFactory;

import java.util.List;
import java.util.Objects;

/**
 * Table view for displaying shares owned by the player.
 *
 * <p>The table shows share quantities, symbols, prices, changes, and sale actions.
 * It updates the provided selection model when a row is clicked.</p>
 */
public class SharesTable extends MillionsTable<Share> {
  private final SharesColumnFactory columnFactory;

  /**
   * Creates a shares table with share columns and row selection handling.
   *
   * @param columnFactory the factory used to create share table columns
   * @param selectionModel the selection model updated when a share row is clicked
   * @throws NullPointerException if columnFactory or selectionModel is null
   */
  public SharesTable(SharesColumnFactory columnFactory, TableSelectionModel<Share> selectionModel) {
    super();

    this.columnFactory = Objects.requireNonNull(columnFactory, "columnFactory cannot be null");
    Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    initializeColumns();

    table.setRowFactory(_ -> {
      TableRow<Share> row = new TableRow<>();

      row.setOnMouseClicked(e -> {
        if (!row.isEmpty()) {
          selectionModel.setSelectedItem(row.getItem());
        }
      });

      return row;
    });
  }

  /**
   * Creates the columns used to display owned shares.
   *
   * @return the table columns for shares
   */
  protected List<TableColumn<Share, ?>> createColumns() {
    return List.of(
      columnFactory.createQuantityColumn(),
      columnFactory.createSymbolColumn(),
      columnFactory.createPriceColumn(),
      columnFactory.createChangeColumn(),
      columnFactory.createSellColumn()
    );
  }
}
