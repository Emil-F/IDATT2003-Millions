package org.edu.ntnu.idatt2003.group49.millions.view.popups;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Request;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

public class ReceiptPopup extends Popup {
  private final PlayerController playerController;

  private final Label symbolLabel = new Label("Milli");
  private final Label cashLabel = new Label("0");
  private final Label priceLabel = new Label("0");
  private final Label totalLabel = new Label("0");

  public ReceiptPopup(PlayerController playerController) {
    this.playerController = playerController;
    super("Receipt");
  }

  @Override
  protected Node createContent() {
    HBox receiptInfo = createReceiptInfo();

    receiptInfo.getStyleClass().add("info-box");
    receiptInfo.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(receiptInfo, Priority.ALWAYS);

    VBox content = new VBox(receiptInfo);
    content.getStyleClass().add("content");

    return content;
  }

  public void show(Request request) {
    symbolLabel.setText(request.symbol());
    cashLabel.setText(ViewUtils.formatNumber(playerController.getMoney()));
    setVisible(true);
    setManaged(true);
  }

  private HBox createReceiptInfo() {
    Label idSymbolLabel = new Label("Symbol:");
    Label idCashLabel = new Label("Cash:");
    Label idPriceLabel = new Label("Price:");

    VBox identifiers = new VBox(idSymbolLabel, idCashLabel, idPriceLabel);

    VBox info = new VBox(symbolLabel, cashLabel, priceLabel);

    return new HBox(identifiers, info);
  }
}
