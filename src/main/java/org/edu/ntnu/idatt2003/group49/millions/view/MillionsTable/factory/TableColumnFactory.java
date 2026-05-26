package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import java.util.function.BiConsumer;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableCellStyler;

/**
 * Base class for table column factories used by the Millions table views.
 *
 * <p>The factory centralizes creation of table columns with shared cell styling and click
 * handling behavior.</p>
 */
public abstract class TableColumnFactory {

  /**
   * Creates a table column factory.
   */
  public TableColumnFactory() {

  }

/**
 * Base class for table column factories used by the Millions table views.
 *
 * <p>The factory centralizes creation of table columns with shared cell styling and click
 * handling behavior.</p>
 */
public abstract class TableColumnFactory {

  /**
   * Creates a table column factory.
   */
  public TableColumnFactory() {

  }

  /**
   * Applies shared cell behavior to a table column.
   *
   * <p>The configured column displays cell values, applies custom styling when row data is
   * available, and invokes the click handler when a non-empty cell is clicked.</p>
   *
   * @param column the table column to configure
   * @param onClick the action to run when a non-empty cell is clicked
   * @param styler the styling callback applied to non-empty cells
   * @param <T> the row item type
   * @param <V> the cell value type
   * @return the configured table column
   */
  public <T, V> TableColumn<T, V> createTableColumn(
      TableColumn<T, V> column,
      BiConsumer<T, V> onClick,
      TableCellStyler<T, V> styler
  ) {
    column.setCellFactory(_ -> {
      TableCell<T, V> cell = new TableCell<T, V>() {
        @Override
        protected void updateItem(V item, boolean empty) {
          super.updateItem(item, empty);

          getStyleClass().add("default-cell");

          if (empty || item == null) {
            setText(null);
            setGraphic(null);
          } else {
            setText(item.toString());
            setGraphic(null);

            T rowItem = getTableRow().getItem();
            if (rowItem != null) {
              styler.style(this, rowItem, item);
            }
          }
        }
      };

      cell.setOnMouseClicked(e -> {
        if (!cell.isEmpty()) {
          T rowItem = cell.getTableRow().getItem();
          V value = cell.getItem();

          if (rowItem != null && value != null) {
            onClick.accept(rowItem, value);
          }
        }
      });

      return cell;
    });

    return column;
  }
}
