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
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class HeaderView extends MillionsView {
  private final ExchangeController exchangeController;
  private final Navigator navigator;
  private final Player player;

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
    HBox topSection = new HBox(createTitle(), navBar(), createUserSection());
    topSection.getStyleClass().add("header");

    VBox body = new VBox(topSection, createControls());
    return body;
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

    return titleContainer;
  }

  private HBox navBar() {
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
    Label netWorth = new Label("Cash:");
    netWorth.getStyleClass().add("header-label");

    Label money = new Label("$" + player.getMoney());
    money.getStyleClass().add("header-label");

    Circle avatar = new Circle(32);
    avatar.getStyleClass().add("header-avatar");
    Image img = new Image(Objects.requireNonNull(getClass().getResource("/images/shrek.png")).toExternalForm());
    avatar.setFill(new ImagePattern(img));

    VBox stats = new VBox(netWorth, money);
    stats.getStyleClass().add("header-stats");

    VBox info = new VBox(avatar);
    info.getStyleClass().add("header-info");

    HBox userSection = new HBox(stats, info);
    userSection.getStyleClass().add("user-section");

    return userSection;
  }

  private HBox createControls() {
    Button advanceButton = createNavButton("Advance");

    HBox controls = new HBox(advanceButton);
    controls.getStyleClass().add("controls-box");

    return controls;
  }

  private Button createNavButton(String name) {
    Button navButton = new Button(name);
    navButton.getStyleClass().add("navbar-btn");

    return navButton;
  }
}
