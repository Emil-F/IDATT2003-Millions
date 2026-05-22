package org.edu.ntnu.idatt2003.group49.millions.view.pages;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;

import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class HeaderView extends MillionsView implements ExchangeObserver {
  private final ExchangeController exchangeController;
  private final Navigator navigator;
  private final Player player;

  private final Label playerMoneyLabel = new Label("0");

  public HeaderView(ExchangeController exchangeController, Navigator navigator, Player player) {
    this.exchangeController = exchangeController;
    this.navigator = navigator;
    this.player = player;

    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/header.css")
    ).toExternalForm());
    getChildren().add(build());
  }

  @Override
  protected Pane build() {
    HBox navbar = createNavBar();
    HBox topSection = new HBox(createTitle(), navbar, createUserSection());
    topSection.getStyleClass().add("header");

    topSection.setSpacing(10);

    HBox.setHgrow(navbar, Priority.ALWAYS);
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

  private HBox createUserSection() {
    Label idPlayerMoneyLabel = new Label("Cash:");
    idPlayerMoneyLabel.getStyleClass().add("header-label");

    playerMoneyLabel.getStyleClass().add("header-label");
    updateUserSection();

    Circle avatar = new Circle(24);
    avatar.getStyleClass().add("header-avatar");
    Image img = new Image(Objects.requireNonNull(getClass().getResource("/images/shrek.png")).toExternalForm());
    avatar.setFill(new ImagePattern(img));

    VBox stats = new VBox(idPlayerMoneyLabel, playerMoneyLabel);
    stats.getStyleClass().add("header-stats");

    VBox info = new VBox(avatar);
    info.getStyleClass().add("header-info");

    HBox userSection = new HBox(stats, info);
    userSection.getStyleClass().add("user-section");

    return userSection;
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

  private void updateUserSection() {
    playerMoneyLabel.setText("$" + player.getMoney().setScale(2, RoundingMode.HALF_UP));
  }

  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    updateUserSection();
  }
}
