package org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.factory;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.popups.BuySharePopup;

import java.util.Objects;
import java.util.logging.Logger;

public class StocksColumnFactory extends TableColumnFactory {
  static Logger logger = Logger.getLogger(StocksColumnFactory.class.getName());
  private final PlayerController playerController;
  private final ExchangeController exchangeController;
  private BuySharePopup buyStockPopup;

  public StocksColumnFactory(ExchangeController exchangeController, PlayerController playerController, BuySharePopup buyStockPopup) {
    this.exchangeController = exchangeController;
    this.playerController = playerController;
    this.buyStockPopup = buyStockPopup;
  }

  public TableColumn<Stock, Number> createIndexColumn(ObservableList<Stock> originalItems) {
    TableColumn<Stock, Number> indexCol = createTableColumn(
      new TableColumn<>("#"),
      (stock, value) -> {
        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {
        cell.setText(value + ".");
      }

    );

    indexCol.setCellValueFactory(cellData -> {
      Stock stock = cellData.getValue();
      int index = originalItems.indexOf(stock) + 1;
      return new SimpleIntegerProperty(index);
    });

    indexCol.setPrefWidth(50);
    return indexCol;
  }

  public TableColumn<Stock, String> createCompanyColumn() {
    TableColumn<Stock, String> companyCol = createTableColumn(
      new TableColumn<>("Company"),
      (stock, value) -> {
        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {

      }

    );

    companyCol.setCellValueFactory(cellData ->
      new SimpleStringProperty(cellData.getValue().getCompany())
    );

    companyCol.setMinWidth(200);
    return companyCol;
  }

  public TableColumn<Stock, String> createSymbolColumn() {
    TableColumn<Stock, String> symbolCol = createTableColumn(
      new TableColumn<>("Symbol"),
      (stock, value) -> {
        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {

      }

    );

    symbolCol.setCellValueFactory(cellData ->
      new SimpleStringProperty(cellData.getValue().getSymbol())
    );

    return symbolCol;
  }

  public TableColumn<Stock, Number> createPriceColumn() {
    TableColumn<Stock, Number> priceCol = createTableColumn(
      new TableColumn<>("Price"),
      (stock, value) -> {
        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {
        cell.setText("$" + value);
      }
    );

    priceCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getSalesPrice().doubleValue())
    );

    return priceCol;
  }

  public TableColumn<Stock, Number> createChangeColumn() {
    TableColumn<Stock, Number> changeCol = createTableColumn(
      new TableColumn<>("Change"),
      (stock, value) -> {
        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {
        MillionsStyler.updateChangeStyle(stock.getCurrentChange().doubleValue(), cell);
      }
    );

    changeCol.setCellValueFactory(cellData ->
      new SimpleDoubleProperty(cellData.getValue().getCurrentChange().doubleValue())
    );

    return changeCol;
  }

  public TableColumn<Stock, String> createBuyColumn() {
    TableColumn<Stock, String> buyColumn = createTableColumn(
      new TableColumn<>(""),
      (stock, value) -> {
        buyStockPopup.show(stock, request -> {
          logger.info("Trying to purchase " + stock.getCompany() + " shares");
          try {
            exchangeController.buy(request);
            logger.info("Player [" + request.player().getName() + "] successfully purchased [" + request.quantity() + "] shares of [" + stock.getCompany() + "] stock");
            request.player().getTransactionArchive().getPurchases(exchangeController.getWeek()).forEach(System.out::println);

            playerController.addValue(exchangeController.getWeek());
          } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            logger.severe("Could not continue with purchase! " + e.getMessage());
            logger.info("Total: " + exchangeController.getStock(request.symbol()).getSalesPrice().multiply(request.quantity()));
            logger.info("QTY: " + request.quantity());
          }
        });

        System.out.println("Clicked stock: " + stock);
        System.out.println("Clicked value: " + value);
      },

      (cell, stock, value) -> {
        cell.getStyleClass().add("buy-cell");
      }
    );

    buyColumn.setCellValueFactory(cellData ->
      new SimpleStringProperty("BUY")
    );

    return buyColumn;
  }

  public TableColumn<Stock, String> createSectorColumn() {
    TableColumn<Stock, String> sectorCol = createTableColumn(
        new TableColumn<>("Sector"),
        (stock, value) -> {
          System.out.println("Clicked sector for stock: " + stock.getSymbol());
        },
        (cell, stock, value) -> {
        }
    );

    sectorCol.setCellValueFactory(cellData ->
        new SimpleStringProperty(cellData.getValue().getSector())
    );

    return sectorCol;
  }

}
