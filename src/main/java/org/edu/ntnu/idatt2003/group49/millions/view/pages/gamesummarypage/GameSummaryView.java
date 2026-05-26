package org.edu.ntnu.idatt2003.group49.millions.view.pages.gamesummarypage;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.model.endgame.GameSummary;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * View for confirming and displaying the end-game summary.
 *
 * <p>The view lets the user cancel, save and exit, or finish the active game.
 * When the game is finished, it displays summary values such as final net worth,
 * profit or loss, status, transactions, and weeks played.</p>
 */
public class GameSummaryView extends MillionsView {
  private final Navigator navigator;
  private final GameController gameController;

  private final VBox content = new VBox();

  /**
   * Creates a game summary view.
   *
   * @param navigator the navigator used to leave the summary page
   * @param gameController the controller used to save, clear, and finish the game
   * @throws NullPointerException if navigator or gameController is null
   */
  public GameSummaryView(Navigator navigator, GameController gameController) {
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.gameController = Objects.requireNonNull(gameController, "gameController cannot be null");

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/theme.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/GameSummary.css")
    ).toExternalForm());

    getChildren().add(build());
  }

  /**
   * Builds the end-game page layout.
   *
   * @return the pane containing the confirmation or summary content
   */
  @Override
  protected Pane build() {
    content.getStyleClass().add("end-game-content");
    showConfirmation();

    VBox page = new VBox(content);
    page.getStyleClass().add("end-game-page");

    return page;
  }

  private void showConfirmation() {
    content.getChildren().clear();

    Label title = new Label("End Game");
    title.getStyleClass().add("end-game-title");

    Label message = new Label(
        "All owned shares will be sold at current market prices. "
            + "This will finish the current game."
    );
    message.getStyleClass().add("end-game-message");
    message.setWrapText(true);

    Button cancelButton = new Button("Cancel");
    cancelButton.getStyleClass().add("end-game-secondary-button");
    cancelButton.setOnAction(event -> navigator.goToDashboard());

    Button exitAndSaveButton = new Button("Save and Exit");
    exitAndSaveButton.getStyleClass().add("end-game-secondary-button");
    exitAndSaveButton.setOnAction(e -> handleSaveAndExit());

    Button confirmButton = new Button("Sell All & Finish");
    confirmButton.getStyleClass().add("end-game-danger-button");
    confirmButton.setOnAction(event -> handleFinishGame());

    HBox actions = new HBox(cancelButton, exitAndSaveButton, confirmButton);
    actions.getStyleClass().add("end-game-actions");

    HBox.setHgrow(cancelButton, Priority.ALWAYS);
    HBox.setHgrow(exitAndSaveButton, Priority.ALWAYS);
    HBox.setHgrow(confirmButton, Priority.ALWAYS);

    cancelButton.setMaxWidth(Double.MAX_VALUE);
    exitAndSaveButton.setMaxWidth(Double.MAX_VALUE);
    confirmButton.setMaxWidth(Double.MAX_VALUE);

    content.getChildren().addAll(title, message, actions);
  }

  private void handleSaveAndExit() {
    gameController.saveGame();
    returnToMainMenu();
  }

  private void handleFinishGame() {
    gameController.finishActiveGame()
        .ifPresentOrElse(this::showSummary, this::returnToMainMenu);
  }

  private void showSummary(GameSummary summary) {
    content.getChildren().clear();

    Label title = new Label("Game Summary");
    title.getStyleClass().add("end-game-title");

    VBox summaryBox = new VBox(
        createSummaryRow("Player", summary.playerName()),
        createSummaryRow("Starting money", formatMoney(summary.startingMoney())),
        createSummaryRow("Final net worth", formatMoney(summary.finalNetWorth())),
        createProfitLossRow(summary),
        createSummaryRow("Final status", summary.status().name()),
        createSummaryRow("Transactions", String.valueOf(summary.transactionCount())),
        createSummaryRow("Weeks played", String.valueOf(summary.weeksPlayed()))
    );
    summaryBox.getStyleClass().add("end-game-summary-box");

    Button mainMenuButton = new Button("Return to Main Menu");
    mainMenuButton.getStyleClass().add("end-game-primary-button");
    mainMenuButton.setMaxWidth(Double.MAX_VALUE);
    mainMenuButton.setOnAction(event -> returnToMainMenu());

    content.getChildren().addAll(title, summaryBox, mainMenuButton);
  }

  private HBox createSummaryRow(String title, String value) {
    Label titleLabel = new Label(title);
    Label valueLabel = new Label(value);

    titleLabel.getStyleClass().add("end-game-summary-title");
    valueLabel.getStyleClass().add("end-game-summary-value");

    HBox row = new HBox(titleLabel, valueLabel);
    row.getStyleClass().add("end-game-summary-row");

    titleLabel.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(titleLabel, Priority.ALWAYS);

    return row;
  }

  private String formatMoney(BigDecimal value) {
    return "$" + ViewUtils.formatNumber(value);
  }

  private HBox createProfitLossRow(GameSummary summary) {
    String value = formatMoney(summary.profitLoss())
        + " ("
        + summary.profitLossPercent().setScale(2, RoundingMode.HALF_UP)
        + "%)";

    HBox row = createSummaryRow("Profit/loss", value);

    Label valueLabel = (Label) row.getChildren().get(1);

    valueLabel.getStyleClass().removeAll("positive-change", "negative-change", "zero-change");

    if (summary.profitLoss().signum() > 0) {
      valueLabel.getStyleClass().add("positive-change");
    } else if (summary.profitLoss().signum() < 0) {
      valueLabel.getStyleClass().add("negative-change");
    } else {
      valueLabel.getStyleClass().add("zero-change");
    }

    return row;
  }

  private void returnToMainMenu() {
    gameController.clearSession();
    navigator.goToLandingPage();
  }
}
