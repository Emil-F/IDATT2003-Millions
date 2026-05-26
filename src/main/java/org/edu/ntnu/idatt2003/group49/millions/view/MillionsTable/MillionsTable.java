package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.List;
import java.util.Objects;

/**
 * Abstract base view for tables used in the Millions application.
 *
 * <p>The class provides shared table styling, sizing, item handling, and column initialization.
 * Subclasses define their specific columns by implementing {@link #createColumns()}.</p>
 *
 * @param <T> the type of item displayed in the table
 */
public abstract class MillionsTable<T> extends MillionsView {
  private final ObservableList<T> list = FXCollections.observableArrayList();
  protected final TableView<T> table = new TableView<>();

  /**
   * Creates an empty table view with shared styling and table configuration.
   */
  public MillionsTable() {
    setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    getStylesheets().addAll(
      Objects.requireNonNull(getClass().getResource("/styles/table.css")).toExternalForm(),
      Objects.requireNonNull(getClass().getResource("/styles/theme.css")).toExternalForm()
    );

    configureTable();

    getChildren().add(build());
  }

  /**
   * Returns the observable list backing the table.
   *
   * @return the table's item list
   */
  public ObservableList<T> getList() {
    return list;
  }

  /**
   * Builds the JavaFX container for the table.
   *
   * @return the pane containing the table
   */
  protected Pane build() {
    VBox vBox = new VBox(table);

    vBox.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    VBox.setVgrow(table, Priority.ALWAYS);
    table.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    return vBox;
  }

  /**
   * Initializes the table columns using the columns supplied by the subclass.
   */
  private void configureTable() {
    table.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    table.setMinHeight(0);

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
  }

  /**
   * Creates the columns displayed by this table.
   *
   * @return the table columns for this table type
   */
  protected final void initializeColumns() {
    table.getColumns().setAll(createColumns());

    table.getColumns().forEach(col -> {
      col.setReorderable(false);
    });
  }

  /**
   * Creates the columns displayed by this table.
   *
   * @return the table columns for this table type
   */
  protected abstract List<TableColumn<T, ?>> createColumns();

  /**
   * Replaces the table contents with the given items.
   *
   * @param items the items to display in the table
   * @throws NullPointerException if items is null
   */
  public void setItems(List<T> items) {
    list.setAll(Objects.requireNonNull(items, "items cannot be null"));
    table.setItems(list);
  }
}
