package org.edu.ntnu.idatt2003.group49.millions.view.popups;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.PurchaseCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.SaleCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Request;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.Consumer;

public class SellSharePopup extends Popup {
  private final PlayerController playerController;

  private final Label errorLabel = new Label();
  private final TextField quantityField = new TextField();
  private final Button sellButton = new Button("Sell");

  private final Label symbolLabel = new Label("Milli");
  private final Label cashLabel = new Label("0");
  private final Label priceLabel = new Label("0");
  private final Label quantityLabel = new Label("0");

  private final Label totalLabel = new Label("0");

  private Share share;
  private Consumer<Request> onSell;
  private BigDecimal price = new BigDecimal("1");

  public SellSharePopup(PlayerController playerController) {
    this.playerController = playerController;
    super("Sell Share");

    quantityField.getStyleClass().add("quantity-field");
    errorLabel.getStyleClass().add("error-label");

    sellButton.getStyleClass().addAll("button-reset", "sell-button");
    sellButton.setMaxHeight(Double.MAX_VALUE);
    sellButton.setMaxWidth(Double.MAX_VALUE);

    sellButton.setOnAction(event -> {
      BigDecimal quantity = new BigDecimal(quantityField.getText());

      Request request = new Request(share.getStock().getSymbol(), quantity, playerController.getPlayer());

      if (onSell != null) {
        onSell.accept(request);
      }

      setContent(createReceipt(request));
    });

    initializePopup();
  }

  @Override
  protected Node createContent() {
    HBox infoBox = createInfoBox();
    HBox spacerBox = new HBox();
    VBox inputBox = createInputBox();
    VBox totalBox = createTotalBox();
    HBox buyBox = new HBox(sellButton);

    infoBox.getStyleClass().add("info-box");
    inputBox.getStyleClass().add("input-box");
    totalBox.getStyleClass().add("purchase-box");
    buyBox.getStyleClass().add("buy-box");

    infoBox.setSpacing(5);

    infoBox.setMaxWidth(Double.MAX_VALUE);
    spacerBox.setMaxHeight(Double.MAX_VALUE);
    inputBox.setMaxWidth(Double.MAX_VALUE);
    buyBox.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(inputBox, Priority.ALWAYS);
    HBox.setHgrow(infoBox, Priority.ALWAYS);
    HBox.setHgrow(sellButton, Priority.ALWAYS);

    VBox content = new VBox(infoBox, spacerBox, inputBox, totalBox, buyBox);
    content.getStyleClass().add("content");

    content.setSpacing(10);

    VBox.setVgrow(spacerBox, Priority.ALWAYS);

    return content;
  }

  public void show(Share share, Consumer<Request> onSell) {
    this.share = Objects.requireNonNull(share);
    this.onSell = Objects.requireNonNull(onSell);
    this.price = share.getStock().getSalesPrice();

    setTitle("Sell " + share.getStock().getCompany() + " Shares");
    quantityField.clear();

    setContent(createContent());
    setPopupSize(300, 350);

    symbolLabel.setText(share.getStock().getSymbol());
    cashLabel.setText("$" + playerController.getMoney().toEngineeringString());
    priceLabel.setText("$" + price.toEngineeringString());
    quantityLabel.setText(playerController.getSumOfQuantities(share.getStock().getSymbol()).toString());

    validateInput();

    setVisible(true);
    setManaged(true);
  }

  private Node createReceipt(Request request) {
    setTitle("Sales Receipt");

    setPopupSize(250, 250);

    Label idCompanyLabel = new Label("Company:");
    Label idSymbolLabel = new Label("Symbol:");
    Label idCashLabel = new Label("Cash:");
    Label idPriceLabel = new Label("Price:");
    Label idQuantityLabel = new Label("Quantity:");
    Label idTotalLabel = new Label("Total:");

    VBox identifiers = new VBox(idCompanyLabel, idSymbolLabel, idCashLabel, idPriceLabel, idQuantityLabel, idTotalLabel);

    VBox info = new VBox(new Label(share.getStock().getCompany()), symbolLabel, cashLabel, priceLabel, new Label(request.quantity().toString()), totalLabel);

    HBox infoBox = new HBox(identifiers, info);
    infoBox.getStyleClass().add("info-box");

    infoBox.setMaxHeight(Double.MAX_VALUE);

    Button closeButton = new Button("Close");
    closeButton.getStyleClass().addAll("button-reset", "close-button");

    closeButton.setOnAction(e -> {
      hide();
    });

    closeButton.setMaxHeight(Double.MAX_VALUE);
    closeButton.setMaxWidth(Double.MAX_VALUE);

    VBox receiptBox = new VBox(infoBox, closeButton);
    receiptBox.getStyleClass().add("receipt-box");

    receiptBox.setSpacing(5);

    VBox.setVgrow(infoBox, Priority.ALWAYS);

    return receiptBox;
  }

  private HBox createInfoBox() {
    Label idSymbolLabel = new Label("Symbol:");
    Label idCashLabel = new Label("Cash:");
    Label idPriceLabel = new Label("Price:");
    Label idQuantityLabel = new Label("Quantity:");

    VBox identifiers = new VBox(idSymbolLabel, idCashLabel, idPriceLabel, idQuantityLabel);

    VBox info = new VBox(symbolLabel, cashLabel, priceLabel, quantityLabel);

    return new HBox(identifiers, info);
  }

  private VBox createInputBox() {
    quantityField.setPromptText("Quantity");

    errorLabel.getStyleClass().addAll("button-reset", "error-label");
    errorLabel.setVisible(false);
    errorLabel.setManaged(false);

    sellButton.setDisable(true);

    quantityField.textProperty().addListener((obs, oldValue, newValue) -> validateInput());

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
      sellButton.setDisable(true);
      totalLabel.setText("0");
      hideError(errorLabel);
      return;
    }

    try {
      BigDecimal quantity = new BigDecimal(quantityField.getText());
      BigDecimal total = new SaleCalculator(
        new Share(share.getStock(), quantity, share.getStock().getSalesPrice()))
        .calculateTotal()
        .setScale(2, RoundingMode.HALF_UP);

      totalLabel.setText("$" + total.toEngineeringString());

      if (quantity.signum() <= 0) {
        showError("Quantity must be greater than 0", errorLabel);
        totalLabel.setText("0");
        sellButton.setDisable(true);
        return;
      }

      if (quantity.compareTo(playerController.getSumOfQuantities(share.getStock().getSymbol())) > 0) {
        showError("Quantity exceeds total number of shares", errorLabel);
        sellButton.setDisable(true);
        return;
      }

      hideError(errorLabel);
      sellButton.setDisable(false);

    } catch (NumberFormatException e) {
      showError("Quantity must be a number", errorLabel);
      sellButton.setDisable(true);
    }
  }
}
