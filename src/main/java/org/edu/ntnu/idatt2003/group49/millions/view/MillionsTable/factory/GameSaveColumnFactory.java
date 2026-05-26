package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

/**
 * Factory for creating table columns that display saved game data.
 */
public class GameSaveColumnFactory extends TableColumnFactory {

  /**
   * Creates a game save column factory.
   */
  public GameSaveColumnFactory() {}

  /**
   * Creates a column showing the week stored in a game save.
   *
   * @return a table column displaying the saved game week
   */
  public TableColumn<GameSave, Number> createWeekColumn() {
    TableColumn<GameSave, Number> weekCol = createTableColumn(
      new TableColumn<>("Week"),
        (_, value) -> {
        },
        (_, save, value) -> {
        }
    );

    weekCol.setCellValueFactory(cellData ->
        new SimpleIntegerProperty(cellData.getValue().currentWeek())
    );

    return weekCol;
  }

  /**
   * Creates a column showing the saved player's name.
   *
   * @return a table column displaying the player name
   */
  public TableColumn<GameSave, String> createNameColumn() {
    TableColumn<GameSave, String> nameCol = createTableColumn(
      new TableColumn<>("Name"),
        (save, value) -> {
        },
        (cell, save, value) -> {
        }
    );

    nameCol.setCellValueFactory(cellData ->
        new SimpleStringProperty(cellData.getValue().player().name())
    );

    return nameCol;
  }

  /**
   * Creates a column showing the saved player's net worth.
   *
   * @return a table column displaying the net worth
   */
  public TableColumn<GameSave, Number> createNetWorthColumn() {
    TableColumn<GameSave, Number> netWorthCol = createTableColumn(
      new TableColumn<>("Net Worth"),
        (save, value) -> {
        },
        (cell, save, value) -> {
          cell.setText("$" + value);
        }
    );

    netWorthCol.setCellValueFactory(cellData ->
        new SimpleDoubleProperty(cellData.getValue().player().netWorth().doubleValue())
    );

    return netWorthCol;
  }

  /**
   * Creates a column showing when the game was last saved.
   *
   * @return a table column displaying the formatted save timestamp
   */
  public TableColumn<GameSave, String> createDateColumn() {
    TableColumn<GameSave, String> dateCol = createTableColumn(
      new TableColumn<>("Last Saved"),
        (save, value) -> {
        },
        (cell, save, value) -> {
        }
    );

    dateCol.setCellValueFactory(cellData -> {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
      LocalDateTime now = LocalDateTime.parse(cellData.getValue().timestamp());

      return new SimpleStringProperty(formatter.format(now));
    });

    return dateCol;
  }
}
