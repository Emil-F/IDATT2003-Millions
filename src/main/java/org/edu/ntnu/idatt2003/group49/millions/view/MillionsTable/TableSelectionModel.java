package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * Stores the selected item for a table as a JavaFX property.
 *
 * <p>The model can be shared between views so selection changes can be observed or updated
 * without exposing the table itself.</p>
 *
 * @param <T> the type of item selected by the table
 */
public class TableSelectionModel<T> {
  private final ObjectProperty<T> selectedItem = new SimpleObjectProperty<>();

  /**
   * Returns the property containing the selected item.
   *
   * @return the selected item property
   */
  public ObjectProperty<T> selectedItemProperty() {
    return selectedItem;
  }

  /**
   * Returns the currently selected item.
   *
   * @return the selected item, or null if no item is selected
   */
  public T getSelectedItem() {
    return selectedItem.get();
  }

  /**
   * Sets the currently selected item.
   *
   * <p>Passing null clears the selection.</p>
   *
   * @param item the item to select, or null to clear the selection
   */
  public void setSelectedItem(T item) {
    selectedItem.set(item);
  }
}
