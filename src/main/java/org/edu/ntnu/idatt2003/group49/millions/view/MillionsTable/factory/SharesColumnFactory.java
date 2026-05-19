package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.SellSharePopup;

import java.math.RoundingMode;

import static org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory.StocksColumnFactory.logger;

public class SharesColumnFactory extends TableColumnFactory {
  private final ExchangeController exchangeController;
  private final PlayerController playerController;
  private final SellSharePopup sellSharePopup;

  public SharesColumnFactory(ExchangeController exchangeController, PlayerController playerController, SellSharePopup sellSharePopup) {
    this.exchangeController = exchangeController;
    this.playerController = playerController;
    this.sellSharePopup = sellSharePopup;
  }

  public TableColumn<Share, Number> createQuantityColumn() {
    TableColumn<Share, Number> qtyCol = createTableColumn(
      new TableColumn<>("QTY"),
      (share, value) -> {
        System.out.println("Clicked share: " + share);
        System.out.println("Clicked value: " + value);
      },

      (cell, share, quantity) -> {

      }

    );

    qtyCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getQuantity().doubleValue())
    );

    return qtyCol;
  }

  public TableColumn<Share, String> createSymbolColumn() {
    TableColumn<Share, String> symbolCol = createTableColumn(
      new TableColumn<>("Symbol"),
      (share, value) -> {
        System.out.println("Clicked share: " + share);
        System.out.println("Clicked value: " + value);
      },

      (cell, share, value) -> {

      }

    );

    symbolCol.setCellValueFactory(cellData ->
      new SimpleStringProperty(cellData.getValue().getStock().getSymbol())
    );

    return symbolCol;
  }

  public TableColumn<Share, Number> createPriceColumn() {
    TableColumn<Share, Number> priceCol = createTableColumn(
      new TableColumn<>("Price"),
      (share, value) -> {
        System.out.println("Clicked share: " + share);
        System.out.println("Clicked value: " + value);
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

  public TableColumn<Share, Number> createChangeColumn() {
    TableColumn<Share, Number> changeCol = createTableColumn(
      new TableColumn<>("Change"),
      (share, value) -> {
        System.out.println("Clicked share: " + share);
        System.out.println("Clicked value: " + value);
      },

      (cell, share, value) -> {
        MillionsStyler.updateChangeStyle(value, cell);
      }
    );

    changeCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getChangeSincePurchase().setScale(2, RoundingMode.HALF_UP).doubleValue())
    );

    return changeCol;
  }

  public TableColumn<Share, String> createSellColumn() {
    TableColumn<Share, String> sellColumn = createTableColumn(
      new TableColumn<>(""),
      (share, value) -> {
        System.out.println("Clicked share: " + share);
        System.out.println("Clicked value: " + value);

        sellSharePopup.show(share, request -> {
          logger.info("Trying to purchase " + share.getStock().getCompany() + " shares");
          try {
            exchangeController.buy(request);
            logger.info("Player [" + request.player().getName() + "] successfully purchased [" + request.quantity() + "] shares of [" + share.getStock().getCompany() + "] stock");
            request.player().getTransactionArchive().getPurchases(exchangeController.getWeek()).forEach(System.out::println);

            playerController.addValue(exchangeController.getWeek());
          } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            logger.severe("Could not continue with purchase! " + e.getMessage());
            System.out.println("Total: " + exchangeController.getStock(request.symbol()).getSalesPrice().multiply(request.quantity()));
            System.out.println("QTY: " + request.quantity());
          }

          System.out.println(request.player().getMoney());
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
