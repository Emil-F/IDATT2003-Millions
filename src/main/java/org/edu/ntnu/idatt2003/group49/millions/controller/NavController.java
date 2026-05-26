package org.edu.ntnu.idatt2003.group49.millions.controller;

import javafx.scene.layout.BorderPane;
import org.edu.ntnu.idatt2003.group49.millions.helper.ViewFactory;

import java.util.logging.Logger;

/**
 * Controls navigation between the main application pages.
 *
 * <p>The controller updates the root {@link BorderPane} with views created by a
 * {@link ViewFactory}.</p>
 */
public class NavController implements Navigator {
  private final Logger logger = Logger.getLogger(getClass().getName());
  private ViewFactory viewFactory;
  private final BorderPane root;

  /**
   * Creates a navigation controller for the given root pane.
   *
   * @param root the root pane where views are displayed
   */
  public NavController(BorderPane root) {
    this.root = root;
  }

  /**
   * Sets the factory used to create views during navigation.
   *
   * @param viewFactory the view factory used by this controller
   */
  public void setViewFactory(ViewFactory viewFactory) {
    this.viewFactory = viewFactory;
  }

  /**
   * Navigates to the dashboard page.
   */
  @Override
  public void goToDashboard() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createDashboardView());
    logger.info("Switched to Dashboard");
  }

  /**
   * Navigates to the landing page.
   */
  @Override
  public void goToLandingPage() {
    root.setTop(null);
    root.setCenter(viewFactory.createLandingPageView());
    logger.info("Switched to Landing page");
  }

  /**
   * Navigates to the trading page.
   */
  @Override
  public void goToTradingPage() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createTradingPageView());
    logger.info("Switched to Trading page");
  }

  /**
   * Navigates to the player page.
   */
  @Override
  public  void  goToPlayerPage() {
    root.setTop(viewFactory.createHeaderView());
    root.setCenter(viewFactory.createPlayerPageView());
  }

  /**
   * Navigates to the game summary page.
   */
  @Override
  public void goToGameSummaryPage() {
    root.setTop(null);
    root.setCenter(viewFactory.createGameSummaryView());

  }
}
