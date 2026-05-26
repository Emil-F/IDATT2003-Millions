package org.edu.ntnu.idatt2003.group49.millions.view.pages.tradingpage;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.controller.filters.StockFilterValues;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TradingTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.StocksColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.BuySharePopup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Trading page view for browsing and buying stocks.
 *
 * <p>The page displays a filterable stock table, detailed information about the selected stock,
 * and a buy popup. It observes exchange updates to refresh stock data while the game runs.</p>
 */
public class TradingPageView extends MillionsView implements ExchangeObserver {
  private final GameSession session;
  private final ExchangeController exchangeController;
  private final TradingTable tradingTable;
  private final StockInfo stockInfo;
  private final TableSelectionModel<Stock> selectionModel;

  private static final String ALL_SECTORS = "All sectors";

  private final TextField searchField = new TextField();
  private final ComboBox<String> sectorComboBox = new ComboBox<>();
  private final ToggleGroup changeFilterGroup = new ToggleGroup();
  private final ToggleButton allButton = new ToggleButton("All");
  private final ToggleButton gainersButton = new ToggleButton("Gainers");
  private final ToggleButton losersButton = new ToggleButton("Losers");
  private final Label resultStatusLabel = new Label();

  /**
   * Creates a trading page view.
   *
   * @param session the active game session containing the selected stock
   * @param exchangeController the controller used to access and filter exchange data
   * @param playerController the controller used when buying shares
   * @throws NullPointerException if session, exchangeController, or playerController is null
   */
  public TradingPageView(GameSession session, ExchangeController exchangeController, PlayerController playerController) {
    this.session = Objects.requireNonNull(session, "session cannot be null");
    this.exchangeController = Objects.requireNonNull(exchangeController, "exchangeController cannot be null");
    Objects.requireNonNull(playerController, "playerController cannot be null");
    this.selectionModel = new TableSelectionModel<>();
    BuySharePopup buyStockPopup = new BuySharePopup(playerController);
    this.tradingTable = new TradingTable(new StocksColumnFactory(exchangeController, playerController, buyStockPopup),  selectionModel);
    this.stockInfo = new StockInfo();
    stockInfo.setStock(session.getSelectedStock());

    getStylesheets().addAll(Objects.requireNonNull(
      getClass().getResource("/styles/tradingpage.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/filterbar.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/theme.css")
    ).toExternalForm());

    getChildren().addAll(build(), buyStockPopup);
  }

  /**
   * Builds the trading page layout.
   *
   * @return the pane containing the stock table, filters, and stock information panel
   */
  @Override
  protected Pane build() {
    selectionModel.selectedItemProperty().addListener((obs, oldStock, newStock) -> {
      stockInfo.setStock(newStock);
      stockInfo.updateStockInfo();
      session.setSelectedStock(newStock);
    });

    updateTable();

    stockInfo.updateStockInfo();
    stockInfo.setMaxHeight(Double.MAX_VALUE);

    // Outer TradingTable wrapper
    tradingTable.setMinHeight(0);
    tradingTable.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    VBox leftBody = new VBox(createFilterBar(), tradingTable);
    leftBody.getStyleClass().add("left-body");

    leftBody.setMinHeight(0);
    leftBody.setMaxHeight(Double.MAX_VALUE);

    // Width behavior for left side
    leftBody.setMinWidth(500);
    leftBody.setPrefWidth(600);
    leftBody.setMaxWidth(1200);

    VBox.setVgrow(tradingTable, Priority.ALWAYS);

    VBox rightBody = new VBox(stockInfo);
    rightBody.getStyleClass().add("right-body");

    rightBody.setMinHeight(0);
    rightBody.setMaxHeight(Double.MAX_VALUE);

    // Width behavior for right side
    rightBody.setMinWidth(400);
    rightBody.setMaxWidth(Double.MAX_VALUE);

    HBox body = new HBox(leftBody, rightBody);
    body.getStyleClass().add("trading-page");
    body.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    // Let both participate in horizontal growth
    HBox.setHgrow(leftBody, Priority.ALWAYS);
    HBox.setHgrow(rightBody, Priority.ALWAYS);

    VBox.setVgrow(stockInfo, Priority.ALWAYS);

    applyFilters();

    return body;
  }

  private void updateTable() {
    List<Stock> stocks = exchangeController.getStockMap().values().stream().toList();
    tradingTable.setItems(stocks);
  }

  /**
   * Refreshes visible stock data when the exchange state changes.
   *
   * @param stockMap the updated stock data
   * @param week the updated exchange week
   */
  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    stockInfo.updateStockInfo();
    applyFilters();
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

    Button clearSearchButton = new Button("X");
    clearSearchButton.getStyleClass().add("filter-search-clear-button");
    clearSearchButton.setVisible(false);
    clearSearchButton.setOnAction(event -> searchField.clear());

    searchField.textProperty().addListener((obs, oldValue, newValue) ->
        clearSearchButton.setVisible(newValue != null && !newValue.isBlank())
    );

    StackPane searchBox = new StackPane(searchField, clearSearchButton);
    searchBox.setMaxWidth(Double.MAX_VALUE);
    StackPane.setAlignment(clearSearchButton, Pos.CENTER_RIGHT);

    sectorComboBox.setItems(FXCollections.observableArrayList(createSectorOptions()));
    sectorComboBox.setValue(ALL_SECTORS);
    sectorComboBox.getStyleClass().addAll("filter-field", "filter-combo");
    sectorComboBox.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(searchBox, Priority.ALWAYS);
    HBox.setHgrow(sectorComboBox, Priority.ALWAYS);

    allButton.setToggleGroup(changeFilterGroup);
    gainersButton.setToggleGroup(changeFilterGroup);
    losersButton.setToggleGroup(changeFilterGroup);

    allButton.setUserData(StockFilterValues.ALL);
    gainersButton.setUserData(StockFilterValues.GAINERS);
    losersButton.setUserData(StockFilterValues.LOSERS);

    allButton.setSelected(true);

    Button clearButton = new Button("Clear");
    clearButton.getStyleClass().add("filter-clear-button");

    resultStatusLabel.getStyleClass().add("filter-status");

    searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    sectorComboBox.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    changeFilterGroup.selectedToggleProperty().addListener((obs, oldValue, newValue) -> applyFilters());
    clearButton.setOnAction(event -> resetFilters());

    topRow.getChildren().addAll(searchBox, sectorComboBox);

    bottomRow.getChildren().addAll(
        allButton,
        gainersButton,
        losersButton,
        clearButton,
        resultStatusLabel
    );

    filterBar.getChildren().addAll(topRow, bottomRow);

    return filterBar;
  }


  private List<String> createSectorOptions() {
    List<String> sectors = exchangeController.getStockMap().values().stream()
        .map(Stock::getSector)
        .distinct()
        .sorted()
        .toList();

    List<String> sectorOptions = new ArrayList<>();
    sectorOptions.add(ALL_SECTORS);
    sectorOptions.addAll(sectors);

    return sectorOptions;
  }

  private void applyFilters() {
    String selectedSector = sectorComboBox.getValue();

    if (ALL_SECTORS.equals(selectedSector)) {
      selectedSector = "";
    }

    StockFilterValues changeFilter = StockFilterValues.ALL;

    if (changeFilterGroup.getSelectedToggle() != null) {
      changeFilter = (StockFilterValues) changeFilterGroup.getSelectedToggle().getUserData();
    }

    List<Stock> filteredStocks = exchangeController.filterStocks(
        searchField.getText(),
        selectedSector,
        changeFilter
    );

    tradingTable.setItems(filteredStocks);

    int totalStocks = exchangeController.getStockMap().size();

    if (filteredStocks.isEmpty()) {
      resultStatusLabel.setText("No stocks found");
    } else {
      resultStatusLabel.setText("Showing " + filteredStocks.size() + " out of " + totalStocks + " stocks");
    }
  }

  private void resetFilters() {
    searchField.clear();
    sectorComboBox.setValue(ALL_SECTORS);
    allButton.setSelected(true);
    applyFilters();
  }
}
