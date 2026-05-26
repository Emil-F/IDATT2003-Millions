package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.GameSaveColumnFactory;

import java.util.List;
import java.util.Objects;

/**
 * Table view for displaying saved games that can be selected for loading.
 *
 * <p>The table shows save metadata and updates the provided selection model when a row
 * is clicked.</p>
 */
public class LoadGameTable extends MillionsTable<GameSave> {
  private final GameSaveColumnFactory columnFactory;

  /**
   * Creates a load-game table with save columns and row selection handling.
   *
   * @param columnFactory the factory used to create save-game table columns
   * @param selectionModel the selection model updated when a save row is clicked
   * @throws NullPointerException if columnFactory or selectionModel is null
   */
  public LoadGameTable(GameSaveColumnFactory columnFactory, TableSelectionModel<GameSave> selectionModel) {
    super();

    this.columnFactory = Objects.requireNonNull(columnFactory, "columnFactory cannot be null");
    Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    initializeColumns();

    table.setRowFactory(_ -> {
      TableRow<GameSave> row = new TableRow<>();

      row.setOnMouseClicked(_ -> {
        if (!row.isEmpty()) {
          selectionModel.setSelectedItem(row.getItem());
        }
      });

      return row;
    });
  }

  /**
   * Creates the columns used to display saved game data.
   *
   * @return the table columns for saved games
   */
  protected List<TableColumn<GameSave, ?>> createColumns() {
    return List.of(
      columnFactory.createWeekColumn(),
      columnFactory.createNameColumn(),
      columnFactory.createNetWorthColumn(),
      columnFactory.createDateColumn()
    );
  }
}
