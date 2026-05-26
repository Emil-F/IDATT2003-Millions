package org.edu.ntnu.idatt2003.group49.millions.view.pages.dashboard;

import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.List;
import java.util.Objects;

/**
 * Dashboard component showing the strongest weekly stock gainers and losers.
 *
 * <p>The component displays two market mover lists and refreshes them from the
 * {@link ExchangeController} when updated.</p>
 */
public class MarketMovers extends MillionsView {
  private static final int LIMIT = 5;

  private final ExchangeController exchangeController;
  private final VBox gainersList;
  private final VBox losersList;

  /**
   * Creates a market movers component for the given exchange controller.
   *
   * @param exchangeController the controller used to retrieve gaining and losing stocks
   * @throws NullPointerException if exchangeController is null
   */
  public MarketMovers(ExchangeController exchangeController) {
    this.exchangeController = Objects.requireNonNull(exchangeController, "exchangeController cannot be null");
    this.gainersList = new VBox();
    this.losersList = new VBox();

    getChildren().add(build());
    update();
  }

  /**
   * Builds the market movers layout.
   *
   * @return the container holding the gainers and losers panels
   */
  @Override
  protected HBox build() {
    VBox gainersPanel = createPanel("This Week's Gainers", gainersList);
    VBox losersPanel = createPanel("This Week's Losers", losersList);

    HBox container = new HBox(gainersPanel, losersPanel);
    container.getStyleClass().add("market-movers");

    HBox.setHgrow(gainersPanel, Priority.ALWAYS);
    HBox.setHgrow(losersPanel, Priority.ALWAYS);

    return container;
  }

  private VBox createPanel(String titleText, VBox list) {
    Label titleLabel = new Label(titleText);
    titleLabel.getStyleClass().add("market-movers-title-label");


    HBox title = new HBox(titleLabel);
    title.getStyleClass().add("market-movers-title");

    list.getStyleClass().add("market-movers-list");

    VBox panel = new VBox(title, list);
    panel.getStyleClass().add("market-movers-panel");
    panel.setMaxWidth(Double.MAX_VALUE);

    return panel;
  }

  /**
   * Refreshes the gainers and losers lists from the exchange controller.
   */
  public void update() {
    updateList(gainersList, exchangeController.getGainers(LIMIT), "No gainers this week");
    updateList(losersList, exchangeController.getLosers(LIMIT), "No losers this week");
  }

  private void updateList(VBox list, List<Stock> stocks, String emptyText) {
    list.getChildren().clear();

    if (stocks.isEmpty()) {
      Label emptyLabel = new Label(emptyText);
      emptyLabel.getStyleClass().add("market-movers-empty");
      list.getChildren().add(emptyLabel);
      return;
    }

    stocks.forEach(stock -> list.getChildren().add(createRow(stock)));
  }

  private HBox createRow(Stock stock) {
    Label symbolLabel = new Label(stock.getSymbol());
    Label companyLabel = new Label(stock.getCompany());
    Label changeLabel = new Label();
    Label priceLabel = new Label("$" + stock.getSalesPrice());

    Tooltip companyTooltip = new Tooltip(stock.getCompany());
    companyTooltip.setShowDelay(Duration.millis(100));
    companyTooltip.setShowDuration(Duration.seconds(10));
    companyTooltip.setHideDelay(Duration.millis(100));

    companyLabel.setTooltip(companyTooltip);

    symbolLabel.getStyleClass().add("market-mover-symbol");
    companyLabel.getStyleClass().add("market-mover-company");
    changeLabel.getStyleClass().add("market-mover-change");
    priceLabel.getStyleClass().add("market-mover-price");

    MillionsStyler.updateChangeStyle(stock.getChangeInWeekRange(2).doubleValue(), changeLabel);

    HBox row = new HBox(symbolLabel, companyLabel, changeLabel, priceLabel);
    row.getStyleClass().add("market-mover-row");

    companyLabel.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(companyLabel, Priority.ALWAYS);

    return row;
  }
}
