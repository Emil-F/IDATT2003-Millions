package org.edu.ntnu.idatt2003.group49.millions.controller;

/**
 * Defines navigation actions for switching between the main application pages.
 *
 * <p>The interface allows views and controllers to request navigation without depending on
 * a concrete navigation controller implementation.</p>
 */
public interface Navigator {

  /**
   * Navigates to the dashboard page.
   */
  void goToDashboard();

  /**
   * Navigates to the landing page.
   */
  void goToLandingPage();

  /**
   * Navigates to the trading page.
   */
  void goToTradingPage();

  /**
   * Navigates to the player page.
   */
  void goToPlayerPage();

  /**
   * Navigates to the game summary page.
   */
  void goToGameSummaryPage();
}
