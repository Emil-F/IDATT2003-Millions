package org.edu.ntnu.idatt2003.group49.millions.helper;

import org.edu.ntnu.idatt2003.group49.millions.controller.ExchangeController;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.HeaderView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.dashboard.DashboardView;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.gamesummarypage.GameSummaryView;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.landingpage.LandingPageView;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.playerpage.PlayerPageView;
import org.edu.ntnu.idatt2003.group49.millions.view.pages.tradingpage.TradingPageView;

import java.util.Objects;

/**
 * Factory for creating the main application views.
 *
 * <p>The factory wires views to the navigator, game controller, save handler, and active
 * game session. Views that depend on exchange updates are registered as observers when
 * they are created.</p>
 */
public class ViewFactory {
  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  /**
   * Creates a view factory with shared application dependencies.
   *
   * @param navigator the navigator used by created views
   * @param gameController the controller used to access the active game session
   * @param saveFileHandler the handler used by landing-page save views
   * @throws NullPointerException if navigator, gameController, or saveFileHandler is null
   */
  public ViewFactory(Navigator navigator, GameController gameController,
                     MillionsSaveFileHandler saveFileHandler) {
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.gameController = Objects.requireNonNull(gameController, "gameController cannot be null");
    this.saveFileHandler = Objects.requireNonNull(saveFileHandler,
      "saveFileHandler cannot be null");
  }

  /**
   * Creates the gameplay header view for the active session.
   *
   * @return the created header view
   * @throws IllegalStateException if no game session is active
   */
  public HeaderView createHeaderView() {
    GameSession session = gameController.getActiveSession()
            .orElseThrow(() -> new IllegalStateException("No active game session"));
    HeaderView headerView = new HeaderView(new ExchangeController(session.getExchange()),
        navigator, new PlayerController(session.getPlayer()));
    session.getExchange().addObserver(headerView);
    return headerView;
  }

  /**
   * Creates the dashboard view for the active session.
   *
   * @return the created dashboard view
   * @throws IllegalStateException if no game session is active
   */
  public DashboardView createDashboardView() {
    GameSession session = gameController.getActiveSession()
        .orElseThrow(() -> new IllegalStateException("No active game session"));
    DashboardView dashboard = new DashboardView(new ExchangeController(session.getExchange()),
        new PlayerController(session.getPlayer()));
    session.getExchange().addObserver(dashboard);
    return dashboard;
  }

  /**
   * Creates the landing page view.
   *
   * @return the created landing page view
   */
  public LandingPageView createLandingPageView() {
    return new LandingPageView(navigator, gameController, saveFileHandler);
  }

  /**
   * Creates the trading page view for the active session.
   *
   * @return the created trading page view
   * @throws IllegalStateException if no game session is active
   */
  public TradingPageView createTradingPageView() {
    GameSession session = gameController.getActiveSession()
        .orElseThrow(() -> new IllegalStateException("No active game session"));
    TradingPageView tradingPageView = new TradingPageView(
        session,
        new ExchangeController(session.getExchange()),
        new PlayerController(session.getPlayer())
    );
    session.getExchange().addObserver(tradingPageView);
    return tradingPageView;
  }

  /**
   * Creates the player page view for the active session.
   *
   * @return the created player page view
   * @throws IllegalStateException if no game session is active
   */
  public PlayerPageView createPlayerPageView() {
    GameSession session = gameController.getActiveSession()
        .orElseThrow(() -> new IllegalStateException("No active game session"));

    Player player = session.getPlayer();

    PlayerPageView playerPageView = new PlayerPageView(
        new PlayerController(player),
        new TableSelectionModel<>()
    );

    session.getExchange().addObserver(playerPageView);

    return playerPageView;
  }

  /**
   * Creates the game summary view.
   *
   * @return the created game summary view
   */
  public GameSummaryView createGameSummaryView() {
    return new GameSummaryView(navigator, gameController);
  }
}
