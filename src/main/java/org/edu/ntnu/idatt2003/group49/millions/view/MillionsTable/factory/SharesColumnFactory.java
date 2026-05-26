package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.SellSharePopup;

import java.math.RoundingMode;

import static org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.StocksColumnFactory.logger;

/**
 * Factory for creating table columns that display shares owned by the player.
 *
 * <p>The created columns show share quantities, symbols, purchase prices, price changes,
 * and sale actions.</p>
 */
public class SharesColumnFactory extends TableColumnFactory {
  private final ExchangeController exchangeController;
  private final PlayerController playerController;
  private final SellSharePopup sellSharePopup;

  /**
   * Creates a shares column factory with the controllers and popup needed by action columns.
   *
   * @param exchangeController the controller used to perform exchange actions
   * @param playerController the controller used to update player-related view data
   * @param sellSharePopup the popup used when selling shares
   */
  public SharesColumnFactory(ExchangeController exchangeController, PlayerController playerController, SellSharePopup sellSharePopup) {
    this.exchangeController = exchangeController;
    this.playerController = playerController;
    this.sellSharePopup = sellSharePopup;
  }

  /**
   * Creates a column showing the quantity owned for each share entry.
   *
   * @return a table column displaying owned quantities
   */
  public TableColumn<Share, Number> createQuantityColumn() {
    TableColumn<Share, Number> qtyCol = createTableColumn(
      new TableColumn<>("QTY"),
      (share, value) -> {
      },

      (cell, share, quantity) -> {

      }

    );

    qtyCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getQuantity().doubleValue())
    );

    return qtyCol;
  }

  /**
   * Creates a column showing the stock symbol for each share entry.
   *
   * @return a table column displaying stock symbols
   */
  public TableColumn<Share, String> createSymbolColumn() {
    TableColumn<Share, String> symbolCol = createTableColumn(
      new TableColumn<>("Symbol"),
      (share, value) -> {
      },

      (cell, share, value) -> {

      }

    );

    symbolCol.setCellValueFactory(cellData ->
      new SimpleStringProperty(cellData.getValue().getStock().getSymbol())
    );

    return symbolCol;
  }

  /**
   * Creates a column showing the purchase price for each share entry.
   *
   * @return a table column displaying purchase prices
   */
  public TableColumn<Share, Number> createPriceColumn() {
    TableColumn<Share, Number> priceCol = createTableColumn(
      new TableColumn<>("Price"),
      (share, value) -> {
      },

      (cell, share, value) -> {
        cell.setText("$" + value);
      }
    );

    priceCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getPurchasePrice().doubleValue())
    );

    return priceCol;
  }

  /**
   * Creates a column showing the percentage change since each share was purchased.
   *
   * @return a table column displaying price changes since purchase
   */
  public TableColumn<Share, Number> createChangeColumn() {
    TableColumn<Share, Number> changeCol = createTableColumn(
      new TableColumn<>("Change"),
      (share, value) -> {
      },

      (cell, share, value) -> {
        MillionsStyler.updateChangeStyle((Double) value, cell);
      }
    );

    changeCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getChangeSincePurchase().setScale(2, RoundingMode.HALF_UP).doubleValue())
    );

    return changeCol;
  }

  /**
   * Creates a column with a sell action for each share entry.
   *
   * @return a table column used to open the sell-share popup
   */
  public TableColumn<Share, String> createSellColumn() {
    TableColumn<Share, String> sellColumn = createTableColumn(
      new TableColumn<>(""),
      (share, value) -> {

        sellSharePopup.show(share, request -> {
          logger.info("Trying to purchase " + share.getStock().getCompany() + " shares");
          try {
            exchangeController.sell(request);
            logger.info("Player [" + request.player().getName() + "] successfully sold [" + request.quantity() + "] shares of [" + share.getStock().getCompany() + "] stock");
            request.player().getTransactionArchive().getSales(exchangeController.getWeek()).forEach(System.out::println);

            playerController.addValue(exchangeController.getWeek());
          } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            logger.severe("Could not continue with sale! " + e.getMessage());
          }
        });
      },

      (cell, share, value) -> {
        cell.getStyleClass().remove("");
        cell.getStyleClass().add("sell-cell");
      }
    );

    sellColumn.setCellValueFactory(cellData ->
      new SimpleStringProperty("SELL")
    );

    return sellColumn;
  }
}
