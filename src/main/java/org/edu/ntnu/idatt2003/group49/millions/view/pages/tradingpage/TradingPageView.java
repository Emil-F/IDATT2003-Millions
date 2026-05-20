package org.edu.ntnu.idatt2003.group49.millions.view.pages.tradingpage;

import javafx.scene.layout.*;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TradingTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.StocksColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.BuySharePopup;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TradingPageView extends MillionsView implements ExchangeObserver {
  private final GameSession session;
  private final ExchangeController exchangeController;
  private final TradingTable tradingTable;
  private final StockInfo stockInfo;
  private final TableSelectionModel<Stock> selectionModel;

  public TradingPageView(GameSession session, ExchangeController exchangeController, PlayerController playerController) {
    this.session = session;
    this.exchangeController = exchangeController;
    this.selectionModel = new TableSelectionModel<>();
    BuySharePopup buyStockPopup = new BuySharePopup(playerController);
    this.tradingTable = new TradingTable(new StocksColumnFactory(exchangeController, playerController, buyStockPopup),  selectionModel);
    this.stockInfo = new StockInfo();
    stockInfo.setStock(session.getSelectedStock());

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/tradingpage.css")
    ).toExternalForm());
    getChildren().addAll(build(), buyStockPopup);
  }

  @Override
  protected Pane build() {
    selectionModel.selectedItemProperty().addListener((obs, oldStock, newStock) -> {
      stockInfo.setStock(newStock);
      stockInfo.updateStockInfo();
      session.setSelectedStock(newStock);
      System.out.println("updated from: " + oldStock + " to " + newStock);
    });

    updateTable();

    stockInfo.updateStockInfo();
    stockInfo.setMaxHeight(Double.MAX_VALUE);

    // Outer TradingTable wrapper
    tradingTable.setMinHeight(0);
    tradingTable.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    VBox leftBody = new VBox(tradingTable);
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

    return body;
  }

  private void updateTable() {
    List<Stock> stocks = exchangeController.getStockMap().values().stream().toList();
    tradingTable.setItems(stocks);
  }

  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    stockInfo.updateStockInfo();
    updateTable();
  }
}
