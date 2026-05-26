package org.edu.ntnu.idatt2003.group49.millions.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import javafx.scene.Scene;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.endgame.GameSummary;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Portfolio;
import org.edu.ntnu.idatt2003.group49.millions.model.player.TransactionArchive;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PlayerSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PortfolioSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.ShareSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.TransactionArchiveSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.TransactionSave;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.TransactionFactory;
import org.edu.ntnu.idatt2003.group49.millions.service.EndGameService;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsCSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;

/**
 * Handles setup, persistence, and lifecycle operations for the active game session.
 *
 * <p>The controller creates new sessions, loads saved sessions, saves the current state,
 * and finishes games by delegating end-game calculation to {@link EndGameService}.</p>
 */
public class GameController {
  static Logger logger = Logger.getLogger(GameSession.class.getName());

  private GameSession activeSession;
  private final MillionsCSVFileHandler fileReader;
  private final MillionsSaveFileHandler saveFileHandler;
  private final EndGameService endGameService;

  private int currentSaveVersion = 1;

  /**
   * Creates a game controller with handlers for stock data and save files.
   *
   * @param fileReader the file handler used to load and save stock data
   * @param saveFileHandler the file handler used to save game state
   * @throws NullPointerException if fileReader or saveFileHandler is null
   */
  public GameController(MillionsCSVFileHandler fileReader,
                        MillionsSaveFileHandler saveFileHandler) {
    this.fileReader = Objects.requireNonNull(fileReader, "fileReader cannot be null");
    this.endGameService = new EndGameService();
    this.saveFileHandler = Objects.requireNonNull(saveFileHandler,
      "saveFileHandler cannot be null");
  }

  /**
   * Sets the JavaFX scene used for keyboard input handling.
   *
   * @param scene the scene receiving keyboard input
   */
  public void setScene(Scene scene) {
  }

  /**
   * Returns the currently active game session, if one has been started or loaded.
   *
   * @return an Optional containing the active session, or empty if no game is active
   */
  public Optional<GameSession> getActiveSession() {
    return Optional.ofNullable(activeSession);
  }

  /**
   * Starts a new game using the provided player data and stock data file.
   *
   * @param name the player's name
   * @param startingMoney the player's starting cash
   * @param csvPath path to the CSV file containing stock data
   * @return an empty Optional if the game starts successfully, otherwise an error message
   */
  public Optional<String> startNewGame(String name, BigDecimal startingMoney, Path csvPath) {
    try {
      Player player = new Player(name, startingMoney);
      List<Stock> stocks = fileReader.readStocks(csvPath);
      Exchange exchange = new Exchange("S&P 500", stocks);

      registerPortfolioValueRecorder(exchange, player);
      activeSession = new GameSession(UUID.randomUUID(), player, exchange);

      return Optional.empty();

    } catch (Exception e) {
      return Optional.of("Could not start game");
    }
  }

  /**
   * Loads a saved game and makes it the active session.
   *
   * @param save the saved game data to load
   * @return an empty Optional if the game loads successfully, otherwise an error message
   */
  public Optional<String> loadGame(GameSave save) {
    try {
      Player player = new Player(save.player().name(), save.player().startingMoney());
      List<Stock> stocks = fileReader.readStocks(Path.of(save.stockDataPath()));
      Exchange exchange = new Exchange("S&P 500", stocks);

      exchange.setWeek(save.currentWeek());
      player.setMoney(save.player().money());

      save.portfolio().shares().forEach(s ->
          player.getPortfolio().addShare(
            new Share(exchange.getStock(s.symbol()), s.quantity(), s.purchasePrice())));

      restorePortfolioValueMap(player, save.portfolio().valueMap(), exchange.getWeek());
      registerPortfolioValueRecorder(exchange, player);

      save.transactionArchive().transactions().forEach(transaction -> {
        TransactionArchive transactionArchive = player.getTransactionArchive();
        TransactionFactory transactionFactory = new TransactionFactory();

        if (transaction.type().equals("Buy")) {
          transactionArchive.add(transactionFactory
              .createPurchase(exchange.getStock(transaction.symbol()), transaction.quantity(),
              transaction.week()));
        } else if (transaction.type().equals("Sell")) {
          transactionArchive.add(transactionFactory
              .createSale(
                new Share(exchange.getStock(
                  transaction.symbol()),
                  transaction.quantity(),
                  transaction.purchasePrice()),
                transaction.quantity(),
                transaction.week()));
        }
      });

      activeSession = new GameSession(save.saveId(), player, exchange);

      return Optional.empty();

    } catch (Exception e) {
      return Optional.of("Could not load game");
    }
  }

  private void restorePortfolioValueMap(
      Player player,
      Map<Integer, BigDecimal> savedValueMap,
      int currentWeek
  ) {
    if (savedValueMap == null || savedValueMap.isEmpty()) {
      player.getPortfolio().addValue(currentWeek);
      return;
    }

    player.getPortfolio().setValueMap(savedValueMap);
  }

  private void registerPortfolioValueRecorder(Exchange exchange, Player player) {
    exchange.addObserver((stockMap, week) -> player.getPortfolio().addValue(week));
  }

  /**
   * Saves the active game session.
   *
   * <p>If no session is active, the method logs a warning and returns without saving.</p>
   */
  public void saveGame() {
    if (activeSession == null) {
      logger.warning("Trying to save with no active session");
      return;
    }

    Exchange exchange = activeSession.getExchange();
    Player player = activeSession.getPlayer();
    Portfolio portfolio = player.getPortfolio();
    TransactionArchive transactionArchive = player.getTransactionArchive();

    PlayerSave playerSave = new PlayerSave(
        player.getName(),
        player.getStartingMoney(),
        player.getMoney(),
        player.getNetWorth()
    );

    List<ShareSave> portfolioShares = portfolio.getShares()
        .stream()
        .map(share -> {
          Stock stock = share.stock();
          return new ShareSave(stock.getSymbol(), share.quantity(), share.purchasePrice());
        }).toList();

    PortfolioSave portfolioSave = new PortfolioSave(
        portfolioShares,
        portfolio.getValueMap()
    );

    List<TransactionSave> transactions = transactionArchive.getAllTransactions()
        .stream()
        .map(transaction -> {
          Share share = transaction.getShare();
          Stock stock = share.stock();
          return new TransactionSave(
            stock.getSymbol(),
            share.quantity(),
            share.purchasePrice(),
            transaction.getWeek(),
            transaction.isCommitted(),
            transaction.getTransactionType()
          );
        }).toList();

    TransactionArchiveSave transactionArchiveSave = new TransactionArchiveSave(transactions);

    Path stockDataPath = Path.of("data/" + activeSession.getGameId() + ".csv");

    GameSave gameSave = new GameSave(
        activeSession.getGameId(),
        LocalDateTime.now().toString(),
        stockDataPath.toString(),
        currentSaveVersion,
        exchange.getWeek(),
        playerSave,
        portfolioSave,
        transactionArchiveSave
    );

    saveFileHandler.saveGame(gameSave);
    fileReader.saveStockData(stockDataPath, exchange.getStockMap());
    currentSaveVersion++;
  }

  /**
   * Clears the active game session.
   */
  public void clearSession() {
    activeSession = null;
  }

  /**
   * Finishes the active game and returns the final game summary.
   *
   * <p>The method also tries to delete the save files belonging to the completed game.</p>
   *
   * @return a summary of the completed game, or empty if no game is active
   */
  public Optional<GameSummary> finishActiveGame() {
    if (activeSession == null) {
      return Optional.empty();
    }

    try {
      Files.deleteIfExists(Path.of("saves/" + activeSession.getGameId() + ".json"));
      Files.deleteIfExists(Path.of("data/" + activeSession.getGameId() + ".csv"));
    } catch (IOException e) {
      logger.severe("Could not delete file. " + e.getMessage());
    }

    return Optional.of(endGameService.finishGame(activeSession));
  }
}
