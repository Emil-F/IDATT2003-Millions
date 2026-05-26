package org.edu.ntnu.idatt2003.group49.millions.view.pages.playerpage;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.util.Objects;

/**
 * Panel displaying summary information about the current player.
 *
 * <p>The panel shows the player's name, cash balance, portfolio value, net worth,
 * and status, and can be refreshed from the player controller.</p>
 */
public class PlayerInfoPanel extends MillionsView {
  private final PlayerController playerController;
  private final Label nameValue = new Label("-");
  private final Label cashValue = new Label("-");
  private final Label portfolioValue = new Label("-");
  private final Label netWorthValue = new Label("-");
  private final Label statusValue = new Label("-");

  /**
   * Creates a player information panel.
   *
   * @param playerController the controller used to retrieve player information
   * @throws NullPointerException if playerController is null
   */
  public PlayerInfoPanel(PlayerController playerController) {
    this.playerController = Objects.requireNonNull(playerController, "playerController cannot be null");

    getChildren().add(build());
  }

  /**
   * Builds the player information panel.
   *
   * @return the pane containing player information rows
   */
  @Override
  protected Pane build() {
    VBox panel = new VBox();
    panel.getStyleClass().add("player-info-panel");

    panel.getChildren().addAll(
        createTitle(),
        createInfoRow("Name", nameValue),
        createInfoRow("Cash", cashValue),
        createInfoRow("Portfolio", portfolioValue),
        createInfoRow("Net Worth", netWorthValue),
        createInfoRow("Status", statusValue)
    );

    updateInfo();

    return panel;
  }

  private Label createTitle() {
    Label title = new Label("Player Info");
    title.getStyleClass().add("section-title");
    title.setMaxWidth(Double.MAX_VALUE);
    title.setAlignment(Pos.CENTER);
    return title;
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

  /**
   * Refreshes the displayed player information from the player controller.
   */
  public void updateInfo() {
    nameValue.setText(playerController.getName());
    cashValue.setText(formatMoney(playerController.getMoney()));
    portfolioValue.setText(formatMoney(playerController.getPortfolioValue()));
    netWorthValue.setText(formatMoney(playerController.getNetWorth()));
    statusValue.setText(playerController.getStatus().toString());
  }

  private String formatMoney(java.math.BigDecimal value) {
    return "$" + ViewUtils.formatNumber(value);
  }

}
