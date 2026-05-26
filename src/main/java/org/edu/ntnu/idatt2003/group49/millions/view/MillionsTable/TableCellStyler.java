package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.TableCell;

/**
 * Functional interface for applying custom styling to table cells.
 *
 * <p>The callback receives the cell, the row item, and the displayed cell value, so callers
 * can adjust text, graphics, or style classes based on row-specific data.</p>
 *
 * @param <S> the row item type
 * @param <V> the cell value type
 */
@FunctionalInterface
public interface TableCellStyler<S, V> {
  /**
   * Applies custom styling or display changes to a table cell.
   *
   * @param cell the table cell to style
   * @param rowItem the item represented by the row
   * @param cellValue the value displayed by the cell
   */
  void style(TableCell<S, V> cell, S rowItem, V cellValue);
}
