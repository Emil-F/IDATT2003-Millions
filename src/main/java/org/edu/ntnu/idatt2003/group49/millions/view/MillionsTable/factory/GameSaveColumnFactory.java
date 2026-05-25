package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameSaveColumnFactory extends TableColumnFactory {
  public GameSaveColumnFactory() {}

  public TableColumn<GameSave, Number> createWeekColumn() {
    TableColumn<GameSave, Number> weekCol = createTableColumn(
      new TableColumn<>("Week"),
      (save, value) -> {
        System.out.println("Clicked save: " + save);
        System.out.println("Clicked value: " + value);
      },
      (cell, save, value) -> {
      }
    );

    weekCol.setCellValueFactory(cellData ->
      new SimpleIntegerProperty(cellData.getValue().currentWeek())
    );

    return weekCol;
  }

  public TableColumn<GameSave, String> createNameColumn() {
    TableColumn<GameSave, String> nameCol = createTableColumn(
      new TableColumn<>("Name"),
      (save, value) -> {
        System.out.println("Clicked save: " + save);
        System.out.println("Clicked value: " + value);
      },
      (cell, save, value) -> {
      }
    );

    nameCol.setCellValueFactory(cellData ->
      new SimpleStringProperty(cellData.getValue().player().name())
    );

    return nameCol;
  }

  public TableColumn<GameSave, Number> createNetWorthColumn() {
    TableColumn<GameSave, Number> netWorthCol = createTableColumn(
      new TableColumn<>("Net Worth"),
      (save, value) -> {
        System.out.println("Clicked save: " + save);
        System.out.println("Clicked value: " + value);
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

  public TableColumn<GameSave, String> createDateColumn() {
    TableColumn<GameSave, String> dateCol = createTableColumn(
      new TableColumn<>("Last Saved"),
      (save, value) -> {
        System.out.println("Clicked save: " + save);
        System.out.println("Clicked value: " + value);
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
