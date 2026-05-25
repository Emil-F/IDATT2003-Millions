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


public class ViewFactory {
  private final Navigator navigator;
  private final GameController gameController;
  private final MillionsSaveFileHandler saveFileHandler;

  public ViewFactory(Navigator navigator, GameController gameController, MillionsSaveFileHandler saveFileHandler) {
    this.navigator = navigator;
    this.gameController = gameController;
    this.saveFileHandler = saveFileHandler;
  }

  public HeaderView createHeaderView() {
    GameSession session = gameController.getActiveSession()
            .orElseThrow(() -> new IllegalStateException("No active game session"));
    HeaderView headerView = new HeaderView(new ExchangeController(session.getExchange()), navigator, new PlayerController(session.getPlayer()));
    session.getExchange().addObserver(headerView);
    return headerView;
  }

  public DashboardView createDashboardView() {
    GameSession session = gameController.getActiveSession()
        .orElseThrow(() -> new IllegalStateException("No active game session"));
    DashboardView dashboard = new DashboardView(new ExchangeController(session.getExchange()), new PlayerController(session.getPlayer()));
    session.getExchange().addObserver(dashboard);
    return dashboard;
  }

  public LandingPageView createLandingPageView() {
    return new LandingPageView(navigator, gameController, saveFileHandler);
  }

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

  public GameSummaryView createGameSummaryView() {
    return new GameSummaryView(navigator, gameController);
  }
}
