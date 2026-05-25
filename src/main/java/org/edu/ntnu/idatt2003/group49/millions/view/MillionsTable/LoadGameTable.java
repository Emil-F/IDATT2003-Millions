package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.GameSaveColumnFactory;

import java.util.List;

public class LoadGameTable extends MillionsTable<GameSave> {
  private final GameSaveColumnFactory columnFactory;

  public LoadGameTable(GameSaveColumnFactory columnFactory, TableSelectionModel<GameSave> selectionModel) {
    super();

    this.columnFactory = columnFactory;

    initializeColumns();

    table.setRowFactory(_ -> {
      TableRow<GameSave> row = new TableRow<>();

      row.setOnMouseClicked(e -> {
        if (!row.isEmpty()) {
          selectionModel.setSelectedItem(row.getItem());
        }
      });

      return row;
    });
  }

  protected List<TableColumn<GameSave, ?>> createColumns() {
    return List.of(
      columnFactory.createWeekColumn(),
      columnFactory.createNameColumn(),
      columnFactory.createNetWorthColumn(),
      columnFactory.createDateColumn()
    );
  }
}
