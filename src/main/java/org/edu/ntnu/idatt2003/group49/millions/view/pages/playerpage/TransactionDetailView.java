package org.edu.ntnu.idatt2003.group49.millions.view.pages.playerpage;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Sale;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.Objects;

public class TransactionDetailView extends MillionsView {
  TableSelectionModel<Transaction> selectionModel;

  private final Label typeLabel = new Label("-");
  private final Label weekValue = new Label("-");
  private final Label companyLabel = new Label("-");
  private final Label symbolLabel = new Label("-");
  private final Label quantityLabel = new Label("-");
  private final Label priceLabel = new Label("-");
  private final Label grossLabel = new Label("-");
  private final Label commissionLabel = new Label("-");
  private final Label taxLabel = new Label("-");
  private final Label totalLabel = new Label("-");
  private final Label committedLabel = new Label("-");
  private final Label priceTitleLabel = new Label("Price");
  private final Label subtotalTitleLabel = new Label("Subtotal");
  private final Label totalTitleLabel = new Label("Total");

  public TransactionDetailView(TableSelectionModel<Transaction> selectionModel) {
    this.selectionModel = Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    selectionModel.selectedItemProperty().addListener((obs, oldTransaction, newTransaction) -> {
      updateDetails(newTransaction);
    });

    getChildren().add(build());
  }

  @Override
  protected Pane build() {
    VBox body = new VBox();
    body.getStyleClass().add("transaction-detail-panel");
    body.setMaxWidth(Double.MAX_VALUE);

    Label title = new Label("Transaction Details");
    title.getStyleClass().add("section-title");
    title.setMaxWidth(Double.MAX_VALUE);
    title.setAlignment(Pos.CENTER);

    body.getChildren().addAll(
        title,
        createInfoRow("Type", typeLabel),
        createInfoRow("Week", weekValue),
        createInfoRow("Company", companyLabel),
        createInfoRow("Symbol", symbolLabel),
        createInfoRow("Quantity", quantityLabel),
        createDynamicInfoRow(priceTitleLabel, priceLabel),
        createDynamicInfoRow(subtotalTitleLabel, grossLabel),
        createInfoRow("Commission", commissionLabel),
        createInfoRow("Tax", taxLabel),
        createDynamicInfoRow(totalTitleLabel, totalLabel),
        createInfoRow("Committed", committedLabel)
    );

    return body;
  }

  private void updateDetails(Transaction transaction) {
    if (transaction == null) {
      priceTitleLabel.setText("Price");
      subtotalTitleLabel.setText("Subtotal");
      totalTitleLabel.setText("Total");

      typeLabel.setText("-");
      weekValue.setText("-");
      companyLabel.setText("-");
      symbolLabel.setText("-");
      quantityLabel.setText("-");
      priceLabel.setText("-");
      grossLabel.setText("-");
      commissionLabel.setText("-");
      taxLabel.setText("-");
      totalLabel.setText("-");
      committedLabel.setText("-");
      return;
    }

    boolean isSale = transaction instanceof Sale;

    if (isSale) {
      priceTitleLabel.setText("Sale price");
      totalTitleLabel.setText("Net received");
    } else {
      priceTitleLabel.setText("Purchase price");
      totalTitleLabel.setText("Total paid");
    }

    typeLabel.setText(transaction.getTransactionType());
    weekValue.setText(String.valueOf(transaction.getWeek()));
    companyLabel.setText(transaction.getShare().getStock().getCompany());
    symbolLabel.setText(transaction.getShare().getStock().getSymbol());
    quantityLabel.setText(transaction.getShare().getQuantity().toString());
    priceLabel.setText("$" + transaction.getCalculator().calculateUnitPrice());
    grossLabel.setText("$" + transaction.getCalculator().calculateGross());
    commissionLabel.setText("$" + transaction.getCalculator().calculateCommission());
    taxLabel.setText("$" + transaction.getCalculator().calculateTax());
    totalLabel.setText("$" + transaction.getCalculator().calculateTotal());
    committedLabel.setText(String.valueOf(transaction.isCommited()));
  }

  private HBox createInfoRow(String labelText, Label valueLabel) {
    HBox row = new HBox();
    row.getStyleClass().add("info-row");

    Label label = new Label(labelText);
    label.getStyleClass().add("info-label");

    valueLabel.getStyleClass().add("info-value");
    valueLabel.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(valueLabel, Priority.ALWAYS);

    row.getChildren().addAll(label, valueLabel);
    return row;
  }

  private HBox createDynamicInfoRow(Label label, Label valueLabel) {
    HBox row = new HBox();
    row.getStyleClass().add("info-row");

    label.getStyleClass().add("info-label");

    valueLabel.getStyleClass().add("info-value");
    valueLabel.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(valueLabel, Priority.ALWAYS);

    row.getChildren().addAll(label, valueLabel);
    return row;
  }


}

