package org.edu.ntnu.idatt2003.group49.millions.view.pages.dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.MillionsTable;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsChart.MillionsChart;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.SharesTable;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.SharesColumnFactory;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.SellSharePopup;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/**
 * Dashboard page showing the player's portfolio overview.
 *
 * <p>The view displays portfolio value, portfolio change, a value chart, market movers,
 * and the player's owned shares. It observes exchange updates to refresh dashboard data
 * during the game.</p>
 */
public class DashboardView extends MillionsView implements ExchangeObserver {
  private final ExchangeController exchangeController;
  private final PlayerController playerController;
  private final MarketMovers marketMovers;

  private final MillionsChart chart;
  private final MillionsTable<Share> table;

  private Label nameLabel;
  private Label valueLabel;
  private Label changeLabel;


  /**
   * Creates a dashboard view for the given exchange and player controllers.
   *
   * @param exchangeController the controller used to access exchange data
   * @param playerController the controller used to access player and portfolio data
   * @throws NullPointerException if exchangeController or playerController is null
   */
  public DashboardView(ExchangeController exchangeController, PlayerController playerController) {
    this.exchangeController = Objects.requireNonNull(exchangeController, "exchangeController cannot be null");
    this.playerController = Objects.requireNonNull(playerController, "playerController cannot be null");

    SellSharePopup sellSharePopup = new SellSharePopup(playerController);
    this.chart = new MillionsChart();
    this.table = new SharesTable(new SharesColumnFactory(exchangeController, playerController, sellSharePopup), new TableSelectionModel<>());
    this.marketMovers = new MarketMovers(exchangeController);

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/dashboard.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/theme.css")
    ).toExternalForm());

    getChildren().addAll(build(), sellSharePopup);
  }

  /**
   * Builds the dashboard layout.
   *
   * @return the pane containing the dashboard content
   */
  @Override
  protected Pane build() {
    Map<Integer, BigDecimal> valueMap = playerController.getPortfolioValueMap();

    if (!valueMap.isEmpty()) {
      Integer startX = valueMap.keySet().stream().toList().getFirst();
      chart.setXStartPos(startX);
    }

    chart.updateYAxis(playerController.getHighestPortfolioValue(), playerController.getLowestPortfolioValue());
    valueMap.forEach(chart::addData);

    chart.updateChartBasedOnMode();

    OwnedShares ownedShares = new OwnedShares(playerController, table);

    ownedShares.setMaxHeight(Double.MAX_VALUE);

    // Outer TradingTable wrapper
    table.setMinHeight(0);
    table.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    VBox leftBody = new VBox(createInfoBar(), chart, marketMovers);
    leftBody.getStyleClass().add("body-left");

    leftBody.setMinHeight(0);
    leftBody.setMaxHeight(Double.MAX_VALUE);

    // Width behavior for left side
    leftBody.setMinWidth(500);
    leftBody.setPrefWidth(600);
    leftBody.setMaxWidth(1200);

    VBox.setVgrow(table, Priority.ALWAYS);

    VBox rightBody = new VBox(ownedShares);
    rightBody.getStyleClass().add("body-right");

    rightBody.setMinHeight(0);
    rightBody.setMaxHeight(Double.MAX_VALUE);

    // Width behavior for right side
    rightBody.setMinWidth(400);
    rightBody.setMaxWidth(Double.MAX_VALUE);

    HBox body = new HBox(leftBody, rightBody);
    body.getStyleClass().add("dashboard");
    body.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    // Let both participate in horizontal growth
    HBox.setHgrow(leftBody, Priority.ALWAYS);
    HBox.setHgrow(rightBody, Priority.ALWAYS);

    VBox.setVgrow(ownedShares, Priority.ALWAYS);

    return body;
  }

  private VBox createLeftBody() {
    VBox leftBody = new VBox(createInfoBar(), chart, marketMovers);
    leftBody.getStyleClass().add("body-left");

    return leftBody;
  }

  private VBox createRightBody() {
    VBox ownedShares = createOwnedShares();

    VBox rightBody = new VBox(ownedShares);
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

  /**
   * Updates the portfolio value and change labels.
   */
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

  /**
   * Updates the dashboard when the exchange state changes.
   *
   * @param stockMap the updated stock data
   * @param week the updated exchange week
   */
  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    playerController.addValue(week);

    updateChart(week);
    updateInfoBar();
    updateOwnedShares();
    marketMovers.update();
  }
}
