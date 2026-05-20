package org.edu.ntnu.idatt2003.group49.millions.view.pages.dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.MillionsTable;
import org.edu.ntnu.idatt2003.group49.millions.view.StockObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsChart.MillionsChart;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.SharesTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.SharesColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.SellSharePopup;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public class DashboardView extends MillionsView implements StockObserver {
  private final ExchangeController exchangeController;
  private final PlayerController playerController;
  private final MarketMovers marketMovers;

  private final MillionsChart chart;
  private final MillionsTable<Share> table;

  private Label nameLabel;
  private Label valueLabel;
  private Label changeLabel;

  private final ObservableList<BigDecimal> stockData = FXCollections.observableArrayList();

  public DashboardView(ExchangeController exchangeController, PlayerController playerController) {
    this.exchangeController = exchangeController;
    this.playerController = playerController;

    SellSharePopup sellSharePopup = new SellSharePopup(playerController);
    this.chart = new MillionsChart();
    this.table = new SharesTable(new SharesColumnFactory(exchangeController, playerController, sellSharePopup), new TableSelectionModel<>());
    this.marketMovers = new MarketMovers(exchangeController);

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/dashboard.css")
    ).toExternalForm());
    getChildren().addAll(build(), sellSharePopup);
  }

  @Override
  protected Pane build() {
    HBox body = new HBox(createLeftBody(), createRightBody());
    body.getStyleClass().add("dashboard");

    Map<Integer, BigDecimal> valueMap = playerController.getPortfolioValueMap();

    if (!valueMap.isEmpty()) {
      Integer startX = valueMap.keySet().stream().toList().getFirst();
      chart.setXStartPos(startX);
    }

    chart.updateYAxis(playerController.getHighestPortfolioValue(), playerController.getLowestPortfolioValue());
    valueMap.forEach(chart::addData);

    chart.updateChartBasedOnMode();

    return body;
  }

  private VBox createLeftBody() {
    Button advanceBtn = new Button("Advance");
    advanceBtn.getStyleClass().add("advance-btn");

    advanceBtn.setOnAction(e -> {
      exchangeController.advance();
      playerController.addValue(exchangeController.getWeek());

      updateChart(exchangeController.getWeek());
      updateInfoBar();
      updateOwnedShares();
      marketMovers.update();
    });

    HBox controls = new HBox(advanceBtn);
    controls.getStyleClass().add("controls");

    VBox leftBody = new VBox(createInfoBar(), chart, marketMovers, controls);
    leftBody.getStyleClass().add("body-left");

    HBox.setHgrow(leftBody, Priority.ALWAYS);

    return leftBody;
  }

  private VBox createRightBody() {
    VBox rightBody = new VBox(createOwnedShares());
    rightBody.getStyleClass().add("body-right");

    HBox.setHgrow(rightBody, Priority.ALWAYS);

    return rightBody;
  }

  private HBox createInfoBar() {
    nameLabel = new Label("Portfolio");
    valueLabel = new Label(playerController.getPortfolioValue().toString());
    changeLabel = new Label(playerController.getPortfolioChange().toString() + "%");

    nameLabel.getStyleClass().add("name");
    valueLabel.getStyleClass().add("price");
    changeLabel.getStyleClass().add("change");

    valueLabel.setMaxHeight(Double.MAX_VALUE);
    changeLabel.setMaxHeight(Double.MAX_VALUE);

    MillionsStyler.updateChangeStyle(playerController.getPortfolioChange().doubleValue(), changeLabel);

    HBox valueSection = new HBox(valueLabel, changeLabel);
    valueSection.getStyleClass().add("value-section");

    valueSection.setMaxHeight(Double.MAX_VALUE);

    HBox infoBar = new HBox(nameLabel, valueSection);
    infoBar.getStyleClass().add("info-bar");
    infoBar.setSpacing(5);

    nameLabel.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(nameLabel, Priority.ALWAYS);

    return infoBar;
  }

  private VBox createOwnedShares() {
    Label ownedSharesLabel = new Label("Owned Shares");
    ownedSharesLabel.getStyleClass().add("owned-shares-label");

    HBox title = new HBox(ownedSharesLabel);
    title.getStyleClass().add("owned-shares-title");

    table.setItems(playerController.getOwnedShares());

    playerController.getOwnedShares().forEach(s -> System.out.println(s.toString()));

    VBox vBox = new VBox(title, table);
    vBox.getStyleClass().add("owned-shares");
    vBox.setSpacing(5);

    return vBox;
  }

  private void updateOwnedShares() {
    table.setItems(playerController.getOwnedShares());
  }

  public void updateInfoBar() {
    nameLabel.setText("Portfolio");
    valueLabel.setText(playerController.getPortfolioValue().toString());
    changeLabel.setText(playerController.getPortfolioChange().toString() + "%");

    MillionsStyler.updateChangeStyle(playerController.getPortfolioChange().doubleValue(), changeLabel);
  }

  private void updateChart(int week) {
    if (playerController.getPortfolioValue().compareTo(BigDecimal.ZERO) != 0) {
      chart.addData(week, playerController.getPortfolioValue());
      chart.updateYAxis(playerController.getHighestPortfolioValue(), playerController.getLowestPortfolioValue());

      if (!playerController.getPortfolioValueMap().isEmpty()) {
        Integer startX = playerController.getPortfolioValueMap().keySet().stream().toList().getFirst();
        chart.setXStartPos(startX);
      }

      chart.updateChartBasedOnMode();

    }
  }

  @Override
  public void update(Map<String, Stock> stockMap, int week) {
  }
}
