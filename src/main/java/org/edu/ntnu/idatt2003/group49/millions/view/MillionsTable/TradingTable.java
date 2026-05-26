package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.StocksColumnFactory;

import java.util.List;
import java.util.Objects;

/**
 * Table view for displaying tradable stocks.
 *
 * <p>The table shows stock details and buy actions, and updates the provided selection model
 * when a stock row is clicked.</p>
 */
public class TradingTable extends MillionsTable<Stock> {
  private final StocksColumnFactory columnFactory;

  /**
   * Creates a trading table with stock columns and row selection handling.
   *
   * @param columnFactory the factory used to create stock table columns
   * @param selectionModel the selection model updated when a stock row is clicked
   * @throws NullPointerException if columnFactory or selectionModel is null
   */
  public TradingTable(StocksColumnFactory columnFactory, TableSelectionModel<Stock> selectionModel) {
    super();

    this.columnFactory = Objects.requireNonNull(columnFactory, "columnFactory cannot be null");
    Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    initializeColumns();

    table.setRowFactory(_ -> {
      TableRow<Stock> row = new TableRow<>();

      row.setOnMouseClicked(e -> {
        if (!row.isEmpty()) {
          selectionModel.setSelectedItem(row.getItem());
        }
      });

      return row;
    });
  }

  /**
   * Creates the columns used to display tradable stocks.
   *
   * @return the table columns for stocks
   */
  @Override
  protected List<TableColumn<Stock, ?>> createColumns() {
    return List.of(
      columnFactory.createIndexColumn(getList()),
      columnFactory.createCompanyColumn(),
      columnFactory.createSymbolColumn(),
      columnFactory.createSectorColumn(),
      columnFactory.createPriceColumn(),
      columnFactory.createChangeColumn(),
      columnFactory.createBuyColumn()
    );
  }
}
