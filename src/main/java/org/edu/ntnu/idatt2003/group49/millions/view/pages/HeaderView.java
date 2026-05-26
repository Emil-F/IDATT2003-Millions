package org.edu.ntnu.idatt2003.group49.millions.view.pages;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;

import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsStyler;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

/**
 * Header view shown during active gameplay.
 *
 * <p>The header provides page navigation, week advancement, end-game navigation,
 * and live player summary information.</p>
 */
public class HeaderView extends MillionsView implements ExchangeObserver {
  private final ExchangeController exchangeController;
  private final Navigator navigator;
  private final PlayerController playerController;

  private final Label playerMoneyLabel = new Label("0");
  private final Label netWorthLabel = new Label("0");
  private final Label netWorthChangeLabel = new Label("0%");
  private final Label statusLabel = new Label("NOVICE");
  private final Label playerNameLabel = new Label("Player");
  private final Label weekLabel = new Label("1");

  /**
   * Creates a header view.
   *
   * @param exchangeController the controller used to advance the exchange
   * @param navigator the navigator used to switch between pages
   * @param playerController the controller used to retrieve player summary data
   * @throws NullPointerException if exchangeController, navigator, or playerController is null
   */
  public HeaderView(ExchangeController exchangeController, Navigator navigator, PlayerController playerController) {
    this.exchangeController = Objects.requireNonNull(
        exchangeController, "exchangeController cannot be null");
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.playerController = Objects.requireNonNull(
        playerController, "playerController cannot be null");

    netWorthLabel.getStyleClass().add("net-worth-label");
    netWorthChangeLabel.getStyleClass().add("net-worth-change");

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/header.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/theme.css")
    ).toExternalForm());

    getChildren().add(build());

    updateHeader();
  }

  /**
   * Builds the header layout.
   *
   * @return the pane containing navigation, player summary, and controls
   */
  @Override
  protected Pane build() {
    VBox title = createTitle();
    HBox navbar = createNavBar();
    VBox netWorth = createNetWorth();

    HBox spacer = new HBox();
    spacer.getStyleClass().add("spacer");

    HBox userSection = createUserSection();

    title.minWidthProperty().bind(userSection.widthProperty());
    title.prefWidthProperty().bind(userSection.widthProperty());
    title.maxWidthProperty().bind(userSection.widthProperty());

    spacer.minWidthProperty().bind(navbar.widthProperty());
    spacer.prefWidthProperty().bind(navbar.widthProperty());
    spacer.maxWidthProperty().bind(navbar.widthProperty());

    HBox topSection = new HBox(title, navbar, netWorth, spacer, userSection);
    topSection.getStyleClass().add("header");

    netWorth.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(netWorth, Priority.ALWAYS);

    return new VBox(topSection, createControls());
  }

  private VBox createTitle() {
    Label title = new Label("Millions");
    title.getStyleClass().add("title");

    Rectangle rect = new Rectangle();
    rect.getStyleClass().add("title-rect");
    rect.widthProperty().bind(title.widthProperty());
    rect.setHeight(5);

    VBox titleContainer = new VBox(title, rect);
    titleContainer.getStyleClass().add("title-container");
    titleContainer.setOnMouseClicked(e -> navigator.goToDashboard());

    return titleContainer;
  }

  private HBox createNavBar() {
    Button buttonDashboard = createNavButton("Dashboard");
    buttonDashboard.setOnAction(e -> navigator.goToDashboard());

    Button buttonTrade = createNavButton("Trade");
    buttonTrade.setOnAction(e -> navigator.goToTradingPage());

    Button buttonPlayer = createNavButton("Player");
    buttonPlayer.setOnAction(e -> navigator.goToPlayerPage());

    HBox nav = new HBox(buttonDashboard, buttonTrade, buttonPlayer);
    nav.getStyleClass().add("navbar");

    return nav;
  }

  private VBox createNetWorth() {
    Label idNetWorthLabel = new Label("Net Worth:");
    idNetWorthLabel.getStyleClass().add("net-worth-id");
    Label idWeekLabel = new Label("Week:");
    idWeekLabel.getStyleClass().add("net-worth-id");
    weekLabel.getStyleClass().add("net-worth-id");

    HBox weekBox = new HBox(idWeekLabel, weekLabel);
    weekBox.setSpacing(5);
    weekBox.getStyleClass().add("cash-box");

    VBox netWorth = new VBox(idNetWorthLabel, netWorthLabel, netWorthChangeLabel, weekBox);
    netWorth.getStyleClass().add("net-worth");

    return netWorth;
  }

  private HBox createUserSection() {
    Circle avatar = new Circle(24);
    avatar.getStyleClass().add("header-avatar");
    Image img = new Image(Objects.requireNonNull(getClass().getResource("/images/shrek.png")).toExternalForm());
    avatar.setFill(new ImagePattern(img));

    VBox infoBox = new VBox(avatar, playerNameLabel);
    infoBox.getStyleClass().add("info-box");

    VBox endBox = new VBox(createEndGameButton());
    endBox.getStyleClass().add("end-box");

    HBox userSection = new HBox(createUserStats(), infoBox, endBox);
    userSection.getStyleClass().add("user-section");

    return userSection;
  }

  private VBox createUserStats() {
    Label idStatusLabel = new Label("Status:");
    Label idPlayerMoneyLabel = new Label("Cash:");

    VBox statusBox = new VBox(idStatusLabel, statusLabel);
    statusBox.getStyleClass().add("status-box");
    VBox cashBox = new VBox(idPlayerMoneyLabel, playerMoneyLabel);
    cashBox.getStyleClass().add("cash-box");

    VBox statsBox = new VBox(statusBox, cashBox);
    statsBox.getStyleClass().add("stats-box");

    return statsBox;
  }

  private HBox createControls() {
    Button advanceButton = createNavButton("Press SPACE to Advance");
    advanceButton.getStyleClass().removeAll();
    advanceButton.getStyleClass().add("advance-btn");
    advanceButton.setOnAction(e -> exchangeController.advance());

    HBox controls = new HBox(advanceButton);
    controls.getStyleClass().add("controls-box");

    return controls;
  }

  private Button createNavButton(String name) {
    Button navButton = new Button(name);
    navButton.getStyleClass().add("navbar-btn");

    return navButton;
  }

  private  Button createEndGameButton() {
    Button button = new Button("Exit");
    button.getStyleClass().add("end-game-btn");
    button.setOnAction(e -> navigator.goToGameSummaryPage());
    return button;
  }

  private void updateHeader() {
    playerMoneyLabel.setText("$" + ViewUtils.formatNumber(playerController.getMoney()));
    netWorthLabel.setText("$" + ViewUtils.formatNumber(playerController.getNetWorth()));
    netWorthChangeLabel.setText(ViewUtils.formatNumber(playerController.getNetWorthChange()) + "%");

    MillionsStyler.updateChangeStyle(playerController.getNetWorthChange().doubleValue(), netWorthChangeLabel);

    statusLabel.setText(playerController.getStatus().name());
    playerNameLabel.setText(playerController.getName());
    weekLabel.setText(String.valueOf(exchangeController.getWeek()));
  }

  /**
   * Refreshes header values when the exchange state changes.
   *
   * @param stockMap the updated stock data
   * @param week the updated exchange week
   */
  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    updateHeader();
  }
}
