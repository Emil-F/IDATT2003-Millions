package org.edu.ntnu.idatt2003.group49.millions.view.popups;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.Consumer;

import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.PurchaseCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Request;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;


/**
 * Popup for buying shares in a selected stock.
 *
 * <p>The popup displays stock and player cash information, validates the requested quantity,
 * sends a buy request through a callback, and shows a purchase receipt.</p>
 */
public class BuySharePopup extends Popup {
  private final PlayerController playerController;

  private final Label errorLabel = new Label();
  private final TextField quantityField = new TextField();
  private final Button buyButton = new Button("Buy");

  private final Label symbolLabel = new Label("Milli");
  private final Label cashLabel = new Label("0");
  private final Label priceLabel = new Label("0");
  private final Label totalLabel = new Label("0");

  private Stock stock;
  private Consumer<Request> onBuy;


  /**
   * Creates a buy-share popup for the given player controller.
   *
   * @param playerController the controller used to access player cash and player data
   * @throws NullPointerException if playerController is null
   */
  public BuySharePopup(PlayerController playerController) {
    super("Buy Share");
    this.playerController = Objects.requireNonNull(
        playerController, "playerController cannot be null");

    quantityField.getStyleClass().add("quantity-field");
    errorLabel.getStyleClass().add("error-label");

    buyButton.getStyleClass().addAll("button-reset", "buy-button");
    buyButton.setMaxHeight(Double.MAX_VALUE);
    buyButton.setMaxWidth(Double.MAX_VALUE);

    buyButton.setOnAction(_ -> {
      BigDecimal quantity = new BigDecimal(quantityField.getText());

      Request request = new Request(stock.getSymbol(), quantity, playerController.getPlayer());

      if (onBuy != null) {
        onBuy.accept(request);
      }

      setContent(createReceipt(request));
    });

    initializePopup();
  }

  /**
   * Creates the buy-share form content.
   *
   * @return the popup content node
   */
  @Override
  protected Node createContent() {
    HBox infoBox = createInfoBox();
    HBox spacerBox = new HBox();
    VBox inputBox = createInputBox();
    VBox totalBox = createTotalBox();
    HBox buyBox = new HBox(buyButton);

    infoBox.getStyleClass().add("info-box");
    inputBox.getStyleClass().add("input-box");
    totalBox.getStyleClass().add("purchase-box");
    buyBox.getStyleClass().add("buy-box");

    infoBox.setMaxWidth(Double.MAX_VALUE);
    spacerBox.setMaxHeight(Double.MAX_VALUE);
    inputBox.setMaxWidth(Double.MAX_VALUE);
    buyBox.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(inputBox, Priority.ALWAYS);
    HBox.setHgrow(infoBox, Priority.ALWAYS);
    HBox.setHgrow(buyButton, Priority.ALWAYS);

    VBox content = new VBox(infoBox, spacerBox, inputBox, totalBox, buyBox);
    content.getStyleClass().add("content");

    content.setSpacing(10);

    VBox.setVgrow(spacerBox, Priority.ALWAYS);

    return content;
  }

  /**
   * Opens the popup for the given stock.
   *
   * @param stock the stock to buy
   * @param onBuy callback invoked with the created buy request
   * @throws NullPointerException if stock or onBuy is null
   */
  public void show(Stock stock, Consumer<Request> onBuy) {
    BigDecimal price;
    this.stock = Objects.requireNonNull(stock, "stock cannot be null");
    this.onBuy = Objects.requireNonNull(onBuy, "onBuy cannot be null");
    price = stock.getSalesPrice();

    setTitle("Buy " + stock.getCompany() + " Shares");
    quantityField.clear();

    setContent(createContent());
    setPopupSize(300, 350);

    symbolLabel.setText(stock.getSymbol());
    cashLabel.setText(formatMoney(playerController.getMoney()));
    priceLabel.setText(formatMoney(price));

    validateInput();

    setVisible(true);
    setManaged(true);
  }

  private Node createReceipt(Request request) {
    setTitle("Purchase Receipt");

    setPopupSize(400, 250);

    HBox infoBox = getHBox(request);
    infoBox.getStyleClass().add("info-box");

    infoBox.setMaxHeight(Double.MAX_VALUE);

    Button closeButton = new Button("Close");
    closeButton.getStyleClass().addAll("button-reset", "close-button");

    closeButton.setOnAction(_ -> hide());

    closeButton.setMaxHeight(Double.MAX_VALUE);
    closeButton.setMaxWidth(Double.MAX_VALUE);

    VBox receiptBox = new VBox(infoBox, closeButton);
    receiptBox.getStyleClass().add("receipt-box");

    receiptBox.setSpacing(5);

    VBox.setVgrow(infoBox, Priority.ALWAYS);

    return receiptBox;
  }

  private HBox getHBox(Request request) {
    Label idCompanyLabel = new Label("Company:");
    Label idSymbolLabel = new Label("Symbol:");
    Label idCashLabel = new Label("Cash:");
    Label idPriceLabel = new Label("Price:");
    Label idQuantityLabel = new Label("Quantity:");
    Label idTotalLabel = new Label("Total:");

    VBox identifiers = new VBox(idCompanyLabel, idSymbolLabel, idCashLabel, idPriceLabel, idQuantityLabel, idTotalLabel);

    VBox info = new VBox(new Label(stock.getCompany()), symbolLabel, cashLabel, priceLabel, new Label(request.quantity().toString()), totalLabel);

    return new HBox(identifiers, info);
  }

  private HBox createInfoBox() {
    Label idSymbolLabel = new Label("Symbol:");
    Label idCashLabel = new Label("Cash:");
    Label idPriceLabel = new Label("Price:");

    VBox identifiers = new VBox(idSymbolLabel, idCashLabel, idPriceLabel);

    VBox info = new VBox(symbolLabel, cashLabel, priceLabel);

    return new HBox(identifiers, info);
  }

  private VBox createInputBox() {
    quantityField.setPromptText("Quantity");

    errorLabel.getStyleClass().addAll("button-reset", "error-label");
    errorLabel.setVisible(false);
    errorLabel.setManaged(false);

    buyButton.setDisable(true);

    quantityField.textProperty().addListener((_, _, _) -> validateInput());

    return new VBox(quantityField, errorLabel);
  }

  private VBox createTotalBox() {
    Label idTotalLabel = new Label("Total:");

    HBox totalBox = new HBox(idTotalLabel, totalLabel);

    totalBox.getStyleClass().add("total-box");
    totalBox.setMaxWidth(Double.MAX_VALUE);
    totalBox.setSpacing(15);

    HBox.setHgrow(totalBox, Priority.ALWAYS);

    return new VBox(totalBox);
  }

  private void validateInput() {
    if (quantityField.getText().isBlank()) {
      buyButton.setDisable(true);
      totalLabel.setText(formatMoney(BigDecimal.ZERO));
      hideError(errorLabel);
      return;
    }

    try {
      BigDecimal quantity = new BigDecimal(quantityField.getText());
      BigDecimal total = new PurchaseCalculator(new Share(stock, quantity, stock.getSalesPrice()))
        .calculateTotal()
        .setScale(2, RoundingMode.HALF_UP);

      totalLabel.setText("$" + total.toEngineeringString());

      if (quantity.signum() <= 0) {
        showError("Quantity must be greater than 0", errorLabel);
        buyButton.setDisable(true);
        return;
      }

      if (playerController.getMoney().compareTo(total) < 0) {
        showError("Insufficient funds", errorLabel);
        buyButton.setDisable(true);
        return;
      }

      hideError(errorLabel);
      buyButton.setDisable(false);

    } catch (NumberFormatException _) {
      showError("Quantity must be a number", errorLabel);
      buyButton.setDisable(true);
    }
  }

  private String formatMoney(BigDecimal value) {
    return "$" + ViewUtils.formatNumber(value);
  }
}
