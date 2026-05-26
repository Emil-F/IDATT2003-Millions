package org.edu.ntnu.idatt2003.group49.millions.view.pages.playerpage;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.controller.filters.TransactionFilterValues;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TransactionTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.TransactionsColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.List;
import java.util.Objects;

/**
 * View component for displaying and filtering the player's transaction archive.
 *
 * <p>The component shows a transaction table with controls for searching by stock,
 * filtering by transaction type, and filtering by week.</p>
 */
public class TransactionArchiveView extends MillionsView {
  private final PlayerController playerController;
  private final TableSelectionModel<Transaction> selectionModel;

  private static final String ALL_TYPES = "All";
  private static final String PURCHASES = "Purchases";
  private static final String SALES = "Sales";

  private final TextField searchField = new TextField();
  private final ComboBox<String> typeComboBox = new ComboBox<>();
  private final TextField weekField = new TextField();
  private final Label resultStatusLabel = new Label();
  private final Label weekErrorLabel = new Label();

  private TransactionTable transactionTable;


  /**
   * Creates a transaction archive view.
   *
   * @param playerController the controller used to retrieve and filter transactions
   * @param selectionModel the shared selection model for selected transactions
   * @throws NullPointerException if playerController or selectionModel is null
   */
  public TransactionArchiveView(PlayerController playerController, TableSelectionModel<Transaction> selectionModel) {
    this.playerController = Objects.requireNonNull(playerController, "playerController cannot be null");
    this.selectionModel = Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    getChildren().add(build());
  }

  /**
   * Builds the transaction archive layout.
   *
   * @return the pane containing the archive title, filters, and transaction table
   */
  @Override
  protected Pane build() {
    VBox archive = new VBox();
    archive.getStyleClass().add("archive-section");
    archive.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    transactionTable = new TransactionTable(
        new TransactionsColumnFactory(),
        selectionModel
    );

    archive.getChildren().add(createTitle());

    if (playerController.getTransactions().isEmpty()) {
      Pane emptyArchiveMessage = createEmptyArchiveMessage();
      VBox.setVgrow(emptyArchiveMessage, Priority.ALWAYS);
      archive.getChildren().add(emptyArchiveMessage);
    } else {
      VBox.setVgrow(transactionTable, Priority.ALWAYS);
      archive.getChildren().addAll(createFilterBar(), transactionTable);
      applyFilters();
    }

    return archive;
  }

  private Label createTitle() {
    Label title = new Label("Transaction Archive");
    title.getStyleClass().add("section-title");
    title.setMaxWidth(Double.MAX_VALUE);
    title.setAlignment(Pos.CENTER);
    return title;
  }

  private Pane createEmptyArchiveMessage() {
    VBox container = new VBox();
    container.getStyleClass().add("empty-archive-container");
    container.setAlignment(Pos.CENTER);
    container.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    Label message = new Label("No transactions yet");
    message.getStyleClass().add("empty-archive-message");

    container.getChildren().add(message);
    return container;
  }

  private VBox createFilterBar() {
    VBox filterBar = new VBox();
    filterBar.getStyleClass().add("filter-bar");

    HBox topRow = new HBox();
    topRow.getStyleClass().add("filter-row");

    HBox bottomRow = new HBox();
    bottomRow.getStyleClass().add("filter-row");

    searchField.setPromptText("Search symbol or company");
    searchField.getStyleClass().addAll("filter-field", "filter-search-field");
    searchField.setMaxWidth(Double.MAX_VALUE);

    typeComboBox.setItems(FXCollections.observableArrayList(ALL_TYPES, PURCHASES, SALES));
    typeComboBox.setValue(ALL_TYPES);
    typeComboBox.getStyleClass().addAll("filter-field", "filter-combo");

    weekField.setPromptText("Week");
    weekField.getStyleClass().addAll("filter-field", "filter-week-field");

    Button clearButton = new Button("Clear");
    clearButton.getStyleClass().add("filter-clear-button");

    resultStatusLabel.getStyleClass().add("filter-status");
    weekErrorLabel.getStyleClass().add("filter-error");

    searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    typeComboBox.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    weekField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    clearButton.setOnAction(event -> resetFilters());

    HBox.setHgrow(searchField, Priority.ALWAYS);

    topRow.getChildren().addAll(searchField, typeComboBox, weekField);
    bottomRow.getChildren().addAll(clearButton, resultStatusLabel, weekErrorLabel);

    filterBar.getChildren().addAll(topRow, bottomRow);
    return filterBar;
  }

  private void applyFilters() {
    Integer week = parseWeekFilter();
    TransactionFilterValues typeFilter = getSelectedTypeFilter();

    List<Transaction> filteredTransactions = playerController.filterTransactions(
        searchField.getText(),
        typeFilter,
        week
    );

    transactionTable.setItems(filteredTransactions);

    Transaction selectedTransaction = selectionModel.getSelectedItem();

    if (selectedTransaction != null && !filteredTransactions.contains(selectedTransaction)) {
      selectionModel.setSelectedItem(null);
    }

    int totalTransactions = playerController.getTransactions().size();

    if (filteredTransactions.isEmpty()) {
      resultStatusLabel.setText("No transactions match the filters");
    } else {
      resultStatusLabel.setText(
          "Showing " + filteredTransactions.size() + " of " + totalTransactions + " transactions"
      );
    }
  }

  private void resetFilters() {
    searchField.clear();
    typeComboBox.setValue(ALL_TYPES);
    weekField.clear();
    weekErrorLabel.setText("");
    applyFilters();
  }

  private Integer parseWeekFilter() {
    String weekText = weekField.getText();

    if (weekText == null || weekText.isBlank()) {
      weekErrorLabel.setText("");
      return null;
    }

    try {
      int week = Integer.parseInt(weekText.trim());

      if (week < 0) {
        weekErrorLabel.setText("Week cannot be negative");
        return null;
      }

      weekErrorLabel.setText("");
      return week;
    } catch (NumberFormatException e) {
      weekErrorLabel.setText("Enter a valid week");
      return null;
    }
  }

  private TransactionFilterValues getSelectedTypeFilter() {
    String selectedType = typeComboBox.getValue();

    if (PURCHASES.equals(selectedType)) {
      return TransactionFilterValues.PURCHASES;
    }

    if (SALES.equals(selectedType)) {
      return TransactionFilterValues.SALES;
    }

    return TransactionFilterValues.ALL;
  }
}
