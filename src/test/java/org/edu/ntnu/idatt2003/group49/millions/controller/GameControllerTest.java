package org.edu.ntnu.idatt2003.group49.millions.controller;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PlayerSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.PortfolioSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.ShareSave;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.TransactionArchiveSave;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsCSVFileHandler;
import org.edu.ntnu.idatt2003.group49.millions.utils.io.MillionsSaveFileHandler;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

  @Test
  void startNewGame_RecordsPortfolioValueWhenExchangeChanges() {
    Stock stock = new Stock("AAPL", "Apple", new BigDecimal("10"));
    GameController controller = new GameController(
        new StubCsvFileHandler(List.of(stock)),
        new StubSaveFileHandler()
    );

    assertTrue(controller.startNewGame("Ada", new BigDecimal("1000"), Path.of("ignored.csv")).isEmpty());

    var session = controller.getActiveSession().orElseThrow();

    session.getExchange().buy("AAPL", BigDecimal.ONE, session.getPlayer());

    Map<Integer, BigDecimal> valueMap = session.getPlayer().getPortfolio().getValueMap();

    assertEquals(List.of(1), new ArrayList<>(valueMap.keySet()));
    assertEquals(new BigDecimal("10"), valueMap.get(1));
  }

  @Test
  void loadGame_RebuildsCurrentPortfolioValueWhenSaveHasNoValueMap() {
    Stock stock = new Stock("AAPL", "Apple", new BigDecimal("10"));
    GameController controller = new GameController(
        new StubCsvFileHandler(List.of(stock)),
        new StubSaveFileHandler()
    );

    GameSave save = new GameSave(
        UUID.randomUUID(),
        "2026-05-26T17:00:00",
        "ignored.csv",
        1,
        3,
        new PlayerSave(
            "Ada",
            new BigDecimal("1000"),
            new BigDecimal("500"),
            new BigDecimal("520")
        ),
        new PortfolioSave(
            List.of(new ShareSave("AAPL", new BigDecimal("2"), new BigDecimal("10"))),
            null
        ),
        new TransactionArchiveSave(List.of())
    );

    assertTrue(controller.loadGame(save).isEmpty());

    Map<Integer, BigDecimal> valueMap = controller.getActiveSession()
        .orElseThrow()
        .getPlayer()
        .getPortfolio()
        .getValueMap();

    assertEquals(List.of(3), new ArrayList<>(valueMap.keySet()));
    assertEquals(new BigDecimal("20"), valueMap.get(3));
  }

  private static class StubCsvFileHandler implements MillionsCSVFileHandler {
    private final List<Stock> stocks;

    private StubCsvFileHandler(List<Stock> stocks) {
      this.stocks = stocks;
    }

    @Override
    public List<Stock> readStocks(Path path) {
      return stocks;
    }

    @Override
    public void saveStockData(Path path, Map<String, Stock> stockMap) {
    }
  }

  private static class StubSaveFileHandler implements MillionsSaveFileHandler {
    @Override
    public GameSave readSaveFile(Path path) {
      return null;
    }

    @Override
    public List<GameSave> readAllSaveFiles(Path path) {
      return List.of();
    }

    @Override
    public void saveGame(GameSave save) {
    }
  }
}
