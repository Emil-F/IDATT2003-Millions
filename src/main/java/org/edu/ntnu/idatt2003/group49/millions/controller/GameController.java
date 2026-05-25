package org.edu.ntnu.idatt2003.group49.millions.controller;

import javafx.scene.Scene;
import org.edu.ntnu.idatt2003.group49.millions.helper.KeyboardInputHandler;
import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Portfolio;
import org.edu.ntnu.idatt2003.group49.millions.model.player.TransactionArchive;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.*;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.CSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsCSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Logger;

/**
 * Handles setup and lifecycle state for the active game session.
 * Creates a new player, loads stock data, creates an exchange, and stores
 * the resulting {@link GameSession}.
 */
public class GameController {
  static Logger logger = Logger.getLogger(GameSession.class.getName());
  private static final DateTimeFormatter FILE_TIME_FORMAT =
    DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

  private GameSession activeSession;
  private final MillionsCSVFileHandler fileReader;
  private final MillionsSaveFileHandler saveFileHandler;
  private Scene scene;

  private int currentSaveVersion = 1;

  /**
   * Creates a game controller with the file reader used to load stock data.
   *
   * @param fileReader reader used to load stocks from a selected file
   * @throws NullPointerException if fileReader is null
   */
  public GameController(MillionsCSVFileHandler fileReader, MillionsSaveFileHandler saveFileHandler) {
    this.fileReader = Objects.requireNonNull(fileReader, "fileReader requires non null");
    this.saveFileHandler = Objects.requireNonNull(saveFileHandler, "saveFileHandler is null");
  }

  public void setScene(Scene scene) {
    this.scene = scene;
  }

  /**
   * Returns the currently active game session, if one has been started.
   *
   * @return an Optional containing the active session, or empty if no game is active
   */
  public Optional<GameSession> getActiveSession() {
    return Optional.ofNullable(activeSession);
  }

  /**
   * Starts a new game using the provided player name, starting money, and stock data file.
   *
   * @param name the player's name
   * @param startingMoney the player's starting cash
   * @param csvPath path to the CSV file containing stock data
   * @return empty Optional if the game was started successfully, otherwise an error message
   */
  public Optional<String> startNewGame(String name, BigDecimal startingMoney, Path csvPath) {
    try{
      Player player = new Player(name, startingMoney);
      List<Stock> stocks = fileReader.readStocks(csvPath);
      Exchange exchange = new Exchange("S&P 500", stocks);
      KeyboardInputHandler keyboardInputHandler = new KeyboardInputHandler(scene, new ExchangeController(exchange), this);

      activeSession = new GameSession(UUID.randomUUID(), player, exchange);

      return Optional.empty();

    } catch (Exception e) {
      return Optional.of("Could not start game");
    }
  }

  public void loadGame(Path path) {

  }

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
        Stock stock = share.getStock();
        return new ShareSave(stock.getSymbol(), share.getQuantity(), share.getPurchasePrice());
      }).toList();

    PortfolioSave portfolioSave = new PortfolioSave(
      portfolioShares,
      portfolio.getValueMap()
    );

    List<TransactionSave> transactions = transactionArchive.getAllTransactions()
      .stream()
      .map(transaction -> {
        Share share = transaction.getShare();
        Stock stock = share.getStock();
        return new TransactionSave(
          stock.getSymbol(),
          share.getQuantity(),
          share.getPurchasePrice(),
          transaction.getWeek(),
          transaction.isCommited(),
          transaction.getTransactionType()
        );
      }).toList();

    TransactionArchiveSave transactionArchiveSave = new TransactionArchiveSave(transactions);

    GameSave gameSave = new GameSave(
      activeSession.getGameId(),
      LocalDateTime.now().toString(),
      currentSaveVersion,
      exchange.getWeek(),
      playerSave,
      portfolioSave,
      transactionArchiveSave
    );

    saveFileHandler.saveGame(gameSave);
    fileReader.saveStockData(Path.of("data/" + gameSave.saveId() + ".csv"), exchange.getStockMap());
    currentSaveVersion++;
  }

  /**
   * Clears the active game session.
   */
  public void clearSession() {
    activeSession = null;
  }

}
