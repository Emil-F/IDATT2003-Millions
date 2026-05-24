package org.edu.ntnu.idatt2003.group49.millions.controller;

import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.edu.ntnu.idatt2003.group49.millions.helper.ViewFactory;

import java.util.logging.Logger;

public class NavController implements Navigator {
  private final Logger logger = Logger.getLogger(getClass().getName());
  private ViewFactory viewFactory;
  private final BorderPane root;

  public NavController(BorderPane root) {
    this.root = root;
  }

  public void setViewFactory(ViewFactory viewFactory) {
    this.viewFactory = viewFactory;
  }

  @Override
  public void goToDashboard() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createDashboardView());
    logger.info("Switched to Dashboard");
  }

  @Override
  public void goToLandingPage() {
    root.setTop(null);
    root.setCenter(viewFactory.createLandingPageView());
    logger.info("Switched to Landing page");
  }

  @Override
  public void goToTradingPage() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createTradingPageView());
    logger.info("Switched to Trading page");
  }

  @Override
  public  void  goToPlayerPage() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createPlayerPageView());
  }

  @Override
  public void goToGameSummaryPage() {
    root.setTop(null);
    root.setCenter(viewFactory.createGameSummaryView());

  }
}
