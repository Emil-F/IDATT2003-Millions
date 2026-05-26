package org.edu.ntnu.idatt2003.group49.millions.service;

import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.endgame.GameSummary;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Sale;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EndGameServiceTest {
  private EndGameService endGameService;
  private Player player;
  private Stock appleStock;
  private Stock nvidiaStock;
  private Exchange exchange;
  private GameSession session;

  @BeforeEach
  void setUp() {
    endGameService = new EndGameService();

    appleStock = new Stock("AAPL", "Apple", new BigDecimal("100"));
    nvidiaStock = new Stock("NVDA", "Nvidia", new BigDecimal("200"));

    exchange = new Exchange("Test exchange", List.of(appleStock, nvidiaStock));
    player = new Player("player", new BigDecimal("10000"));

    session = new GameSession(UUID.randomUUID(), player, exchange);
  }

  @Test
  void finishGame_ThrowsWhenSessionIsNull() {
    assertThrows(NullPointerException.class, () -> endGameService.finishGame(null));
  }

  @Test
  void finishGame_WithOneOwnedShare_SellsShareAndCreatesSaleTransaction() {
    Share share = new Share(appleStock, new BigDecimal("10"), new BigDecimal("80"));
    player.getPortfolio().addShare(share);

    GameSummary summary = endGameService.finishGame(session);

    List<Transaction> transactions = player.getTransactionArchive().getAllTransactions();

    assertAll(
        () -> assertTrue(player.getPortfolio().getShares().isEmpty()),
        () -> assertEquals(1, transactions.size()),
        () -> assertInstanceOf(Sale.class, transactions.getFirst()),
        () -> assertTrue(transactions.getFirst().isCommitted()),
        () -> assertEquals(0, player.getMoney().compareTo(summary.finalCash())),
        () -> assertEquals(0, player.getNetWorth().compareTo(summary.finalNetWorth())),
        () -> assertEquals(1, summary.transactionCount())
    );
  }

  @Test
  void finishGame_WithMultipleStocks_CreatesOneSalePerStock() {
    Share appleShare = new Share(appleStock, new BigDecimal("5"), new BigDecimal("80"));
    Share nvidiaShare = new Share(nvidiaStock, new BigDecimal("3"), new BigDecimal("150"));

    player.getPortfolio().addShare(appleShare);
    player.getPortfolio().addShare(nvidiaShare);

    GameSummary summary = endGameService.finishGame(session);

    List<Transaction> transactions = player.getTransactionArchive().getAllTransactions();

    assertAll(
        () -> assertTrue(player.getPortfolio().getShares().isEmpty()),
        () -> assertEquals(2, transactions.size()),
        () -> assertTrue(transactions.stream().allMatch(transaction -> transaction instanceof Sale)),
        () -> assertEquals(2, summary.transactionCount())
    );
  }

  @Test
  void finishGame_CalculatesFinalCashAndProfitLoss() {
    Share share = new Share(appleStock, new BigDecimal("10"), new BigDecimal("80"));
    player.getPortfolio().addShare(share);

    GameSummary summary = endGameService.finishGame(session);

    BigDecimal expectedFinalMoney = new BigDecimal("10933.00");
    BigDecimal expectedProfitLoss = new BigDecimal("933.00");
    BigDecimal expectedProfitLossPercent = new BigDecimal("9.3300");

    assertAll(
        () -> assertEquals(0, expectedFinalMoney.compareTo(player.getMoney())),
        () -> assertEquals(0, expectedFinalMoney.compareTo(summary.finalCash())),
        () -> assertEquals(0, expectedFinalMoney.compareTo(summary.finalNetWorth())),
        () -> assertEquals(0, expectedProfitLoss.compareTo(summary.profitLoss())),
        () -> assertEquals(0, expectedProfitLossPercent.compareTo(summary.profitLossPercent()))
    );
  }

}