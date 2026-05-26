package org.edu.ntnu.idatt2003.group49.millions.view.pages.tradingpage;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsChart.MillionsChart;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * View component displaying details for the selected stock.
 *
 * <p>The component shows identifying stock information, price statistics, current change,
 * and a chart of historical prices.</p>
 */
public class StockInfo extends MillionsView {
  private Stock stock;
  private final MillionsChart chart;

  private Label symbolLabel;
  private Label companyLabel;
  private Label sectorLabel;
  private Label priceLabel;
  private Label changeLabel;
  private Label highestLabel;
  private Label lowestLabel;

  /**
   * Creates a stock information component with a placeholder stock.
   */
  public StockInfo() {
    this.chart = new MillionsChart();
    this.stock = new Stock("-", "-", BigDecimal.valueOf(100));

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/tradingpage.css")
    ).toExternalForm());
   getChildren().add(build());
  }

  /**
   * Sets the stock displayed by this component.
   *
   * @param stock the stock to display
   * @throws NullPointerException if stock is null
   */
  public void setStock(Stock stock) {
    this.stock = Objects.requireNonNull(stock, "stock cannot be null");
  }

  /**
   * Builds the stock information layout.
   *
   * @return the pane containing the stock chart and information section
   */
  @Override
  protected Pane build() {
    HBox infoSection = createInfoSection();
    VBox chartSection = new VBox(title(), chart);

    VBox stockInfo = new VBox(chartSection, infoSection);
    stockInfo.getStyleClass().add("stock-info");

    stockInfo.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    chartSection.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

    chart.setMaxHeight(Double.MAX_VALUE);
    chart.getChart().setMaxHeight(Double.MAX_VALUE);

    chartSection.setMinHeight(0);

    VBox.setVgrow(chart.getChart(), Priority.ALWAYS);
    VBox.setVgrow(chart, Priority.ALWAYS);
    VBox.setVgrow(chartSection, Priority.ALWAYS);

    // Usually do NOT let this grow if it should only take its natural height
    VBox.setVgrow(infoSection, Priority.NEVER);

    return stockInfo;
  }

  private HBox title() {
    this.companyLabel = new Label(stock.getCompany());
    companyLabel.getStyleClass().add("company-label");

    HBox title = new HBox();
    title.getStyleClass().add("title");
    title.getChildren().add(companyLabel);

    HBox.setHgrow(companyLabel, Priority.ALWAYS);

    return title;
  }

  private HBox createInfoSection() {
    this.symbolLabel = new Label(stock.getSymbol());
    this.sectorLabel = new Label(stock.getSector());
    this.priceLabel = new Label(formatMoney(stock.getSalesPrice()));
    this.changeLabel = new Label(stock.getCurrentChange().toString());
    this.highestLabel = new Label(formatMoney(stock.getHighestPrice()));
    this.lowestLabel = new Label(formatMoney(stock.getLowestPrice()));

    symbolLabel.getStyleClass().addAll("info-label", "symbol-label");
    sectorLabel.getStyleClass().addAll("info-label", "sector-label");
    priceLabel.getStyleClass().addAll("info-label", "price-label");
    changeLabel.getStyleClass().addAll("info-label", "change-label");
    highestLabel.getStyleClass().addAll("info-label", "highest-label");
    lowestLabel.getStyleClass().addAll("info-label", "lowest-label");

    symbolLabel.setMaxWidth(Double.MAX_VALUE);
    sectorLabel.setMaxWidth(Double.MAX_VALUE);
    priceLabel.setMaxWidth(Double.MAX_VALUE);
    changeLabel.setMaxWidth(Double.MAX_VALUE);
    highestLabel.setMaxWidth(Double.MAX_VALUE);
    lowestLabel.setMaxWidth(Double.MAX_VALUE);

    VBox identifierBox = createIdentifierBox();
    VBox infoBox = createInfoBox();

    HBox.setHgrow(identifierBox, Priority.ALWAYS);
    HBox.setHgrow(infoBox, Priority.ALWAYS);

    HBox infoSection = new HBox(identifierBox, infoBox);
    infoSection.getStyleClass().add("info-section");

    infoSection.setMaxHeight(Double.MAX_VALUE);

    return infoSection;
  }

  private VBox createIdentifierBox() {
    Label symbolIDLabel = new Label("Symbol:");
    Label sectorIDLabel = new Label("Sector: ");
    Label priceIDLabel = new Label("Current price:");
    Label changeIDLabel = new Label("Change:");
    Label highestIDLabel = new Label("Highest price:");
    Label lowestIDLabel = new Label("Lowest price:");

    symbolIDLabel.getStyleClass().addAll("identifier-label");
    sectorIDLabel.getStyleClass().addAll("identifier-label");
    priceIDLabel.getStyleClass().addAll("identifier-label");
    changeIDLabel.getStyleClass().addAll("identifier-label");
    highestIDLabel.getStyleClass().addAll("identifier-label");
    lowestIDLabel.getStyleClass().addAll("identifier-label");

    symbolIDLabel.setMaxWidth(Double.MAX_VALUE);
    sectorIDLabel.setMaxWidth(Double.MAX_VALUE);
    priceIDLabel.setMaxWidth(Double.MAX_VALUE);
    changeIDLabel.setMaxWidth(Double.MAX_VALUE);
    highestIDLabel.setMaxWidth(Double.MAX_VALUE);
    lowestIDLabel.setMaxWidth(Double.MAX_VALUE);

    VBox identifierBox = new VBox();

    identifierBox.getStyleClass().add("identifier-box");

    identifierBox.getChildren().addAll(
      symbolIDLabel,
      sectorIDLabel,
      priceIDLabel,
      changeIDLabel,
      highestIDLabel,
      lowestIDLabel
    );

    return identifierBox;
  }

  private VBox createInfoBox() {
    VBox infoBox = new VBox();

    infoBox.getStyleClass().add("info-box");

    infoBox.getChildren().addAll(
      symbolLabel,
      sectorLabel,
      priceLabel,
      changeLabel,
      highestLabel,
      lowestLabel
    );

    return infoBox;
  }

  /**
   * Refreshes labels and chart data from the currently selected stock.
   */
  public void updateStockInfo() {
    companyLabel.setText(stock.getCompany());
    symbolLabel.setText(stock.getSymbol());
    sectorLabel.setText(stock.getSector());
    priceLabel.setText(formatMoney(stock.getSalesPrice()));
    changeLabel.setText(stock.getCurrentChange().toString());
    highestLabel.setText(formatMoney(stock.getHighestPrice()));
    lowestLabel.setText(formatMoney(stock.getLowestPrice()));

    MillionsStyler.updateChangeStyle(stock.getCurrentChange().doubleValue(), changeLabel);

    chart.clearData();
    int week = 1;
    for (BigDecimal price : stock.getHistoricalPrices()) {
      chart.addData(week, price);
      week++;
    }

    chart.updateYAxis(stock.getHighestPrice(), stock.getLowestPrice());
  }

  private String formatMoney(BigDecimal value) {
    return "$" + ViewUtils.formatNumber(value);
  }
}
