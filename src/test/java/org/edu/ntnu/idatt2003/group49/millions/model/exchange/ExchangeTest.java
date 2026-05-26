package org.edu.ntnu.idatt2003.group49.millions.model.exchange;

import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.TransactionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExchangeTest {

  private Exchange exchange;
  private List<Stock> stocks;
  private TransactionFactory transactionFactory;
  private final Stock nvidiaStock = new Stock("NVDA", "Nvidia", new BigDecimal("191.27"));
  private final Stock appleStock = new Stock("AAPL", "Apple", new BigDecimal("276.43"));
  private final Stock microsoftStock = new Stock("MSFT", "Microsoft", new BigDecimal("404.68"));
  private final Stock amazonStock = new Stock("AMZN", "Amazon", new BigDecimal("204.62"));
  private final Stock googleStockA = new Stock("GOOGL", "Alphabet Inc. (Class A)", new BigDecimal("311.20"));
  private final Stock googleStockB = new Stock("GOOG", "Alphabet Inc. (Class C)", new BigDecimal("311.62"));

  @BeforeEach
  void setUp() {
    stocks = new ArrayList<>();
    stocks.add(nvidiaStock);
    stocks.add(appleStock);
    stocks.add(microsoftStock);
    stocks.add(amazonStock);
    stocks.add(googleStockA);
    stocks.add(googleStockB);

    transactionFactory = new TransactionFactory();
    exchange = new Exchange("Nasdaq", stocks, transactionFactory);
  }

  @Test
  void constructor_ThrowsWhenNameIsNull() {
    assertThrows(NullPointerException.class, () -> new Exchange(null, stocks));
  }

  @Test
  void constructor_ThrowsWhenStocksIsNull() {
    assertThrows(NullPointerException.class, () -> new Exchange("Nasdaq", null));
  }

  @Test
  void constructor_ThrowsWhenStocksIsEmpty() {
    assertThrows(IllegalArgumentException.class, () -> new Exchange("Nasdaq", new ArrayList<>()));
  }

  @Test
  void constructor_ThrowsWhenTransactionFactoryIsNull() {
    assertThrows(NullPointerException.class,
            () -> new Exchange("Nasdaq", stocks, null));
  }

  @Test
  void hasStock_ThrowsWhenSymbolIsNull() {
    assertThrows(NullPointerException.class, () -> exchange.hasStock(null));
  }

  @Test
  void hasStock_ReturnsTrueIfStockExists() {
    assertTrue(exchange.hasStock("NVDA"));
  }

  @Test
  void hasStock_ReturnsFalseIfStockDoesNotExists() {
    assertFalse(exchange.hasStock("NTNU"));
  }

  @Test
  void getStock_ThrowsWhenSymbolIsNull() {
    assertThrows(NullPointerException.class, () -> exchange.getStock(null));
  }

  @Test
  void getStock_GetsStockWithSymbol() {
    assertEquals(nvidiaStock, exchange.getStock("NVDA"));
  }

  @Test
  void findStocks_ThrowsWhenSearchTermIsNull() {
    assertThrows(NullPointerException.class, () -> exchange.findStocks(null));
  }

  @Test
  void findStocks_findsAllStocksMatchingSearchTerm() {
    String searchTerm = "GO";

    List<Stock> stocks = exchange.findStocks(searchTerm);

    assertAll(
        () -> assertFalse(stocks.isEmpty()),
        () -> assertTrue(stocks.stream()
            .allMatch(stock ->
                stock.getSymbol().contains(searchTerm) ||
                stock.getCompany().contains(searchTerm))),
        () -> assertTrue(stocks.contains(googleStockA)),
        () -> assertTrue(stocks.contains(googleStockB))
    );
  }

  @Test
  void buy_ThrowsWhenSymbolIsNull() {
    assertThrows(NullPointerException.class,
        () -> exchange.buy(null, new BigDecimal("100"), new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void buy_ThrowsWhenQuantityIsNull() {
    assertThrows(NullPointerException.class,
        () -> exchange.buy("NVDA", null, new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void buy_ThrowsWhenPlayerIsNull() {
    assertThrows(NullPointerException.class, () -> exchange.buy("NVDA", new BigDecimal("100"), null));
  }

  @Test
  void buy_ThrowsWhenQuantityIsNegative() {
    assertThrows(IllegalArgumentException.class,
        () -> exchange.buy("NVDA", new BigDecimal("-100"), new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void buy_ThrowsWhenQuantityIsZero() {
    assertThrows(IllegalArgumentException.class,
        () -> exchange.buy("NVDA", new BigDecimal("0"), new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void buy_ThrowsWhenStockDoesNotExistWithinExchange() {
    assertThrows(IllegalArgumentException.class,
        () -> exchange.buy("NTNU", new BigDecimal("100"), new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void buy_CommitsPurchaseToPlayer() {
    Transaction purchase = exchange
        .buy("NVDA", new BigDecimal("1"), new Player("Steve", new BigDecimal("1000")));

    assertTrue(purchase.isCommitted());
  }
  @Test
  void sell_ThrowsWhenShareIsNull() {
    assertThrows(NullPointerException.class,
            () -> exchange.sell((Share) null, new BigDecimal("1"), new Player("Steve", new BigDecimal("1000"))));
  }

  @Test
  void sell_ThrowsWhenPlayerIsNull() {
    assertThrows(NullPointerException.class,
            () -> exchange.sell(
                    new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice()),
                    new BigDecimal("1"),
                    null
            ));
  }
  @Test
  void sell_ThrowsWhenPlayerDoesNotOwnShare() {
    Player player = new Player("Steve", new BigDecimal("1000"));
    Share share = new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice());

    assertThrows(IllegalStateException.class,
            () -> exchange.sell(share, new BigDecimal("1"), player));
  }

  @Test
  void sell_CommitsSaleToPlayer() {
    Player player = new Player("Steve", new BigDecimal("1000"));
    Share share = new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice());

    player.getPortfolio().addShare(share);

    Transaction sale = exchange.sell(share, new BigDecimal("1"), player);
    assertTrue(sale.isCommitted());
  }

  @Test
  void sell_ThrowsWhenQuantityToSellIsNull() {
    Player player = new Player("Steve", new BigDecimal("1000"));
    Share share = new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice());
    player.getPortfolio().addShare(share);

    assertThrows(NullPointerException.class,
            () -> exchange.sell(share, null, player));
  }

  @Test
  void sell_ThrowsWhenQuantityToSellIsZero() {
    Player player = new Player("Steve", new BigDecimal("1000"));
    Share share = new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice());
    player.getPortfolio().addShare(share);

    assertThrows(IllegalArgumentException.class,
            () -> exchange.sell(share, BigDecimal.ZERO, player));
  }

  @Test
  void sell_ThrowsWhenQuantityToSellIsGreaterThanOwnedQuantity() {
    Player player = new Player("Steve", new BigDecimal("1000"));
    Share share = new Share(nvidiaStock, new BigDecimal("1"), nvidiaStock.getSalesPrice());
    player.getPortfolio().addShare(share);

    assertThrows(IllegalArgumentException.class,
            () -> exchange.sell(share, new BigDecimal("2"), player));
  }
  @Test
  void sell_WithSymbol_SellsFromTotalHoldingUsingFifo() {
    Player player = new Player("Steve", new BigDecimal("1000"));

    Share firstShare = new Share(nvidiaStock, BigDecimal.TEN, new BigDecimal("100"));
    Share secondShare = new Share(nvidiaStock, BigDecimal.TEN, new BigDecimal("200"));

    player.getPortfolio().addShare(firstShare);
    player.getPortfolio().addShare(secondShare);

    Transaction sale = exchange.sell("NVDA", new BigDecimal("15"), player);

    assertTrue(sale.isCommitted());

    List<Share> remainingShares = player.getPortfolio().getShares("NVDA");

    //tester at det bare er et share objekt av nvidia igjen
    assertEquals(1, remainingShares.size());

    // tester at FIFO fjernet første NVDA-lot og bare rest-lot står igjen
    assertEquals(0, new BigDecimal("5").compareTo(remainingShares.getFirst().getQuantity()));

    //tester at kjøpsprisen på de resterende sharesene er 200 per
    assertEquals(0, new BigDecimal("200").compareTo(remainingShares.getFirst().getPurchasePrice()));
  }


  @Test
  void advance_IncrementsWeekByOne() {
    int weekBefore = exchange.getWeek();

    exchange.advance();

    int weekAfter = exchange.getWeek();
    assertEquals(weekBefore + 1, weekAfter);
  }

  @Test
  void advance_UpdatesPricesOfEachStock() {
    Map<String, Stock> beforeStockMap = exchange.getStockMap();
    BigDecimal nvidiaBefore = beforeStockMap.get("NVDA").getSalesPrice();
    BigDecimal appleBefore = beforeStockMap.get("AAPL").getSalesPrice();

    exchange.advance();

    Map<String, Stock> afterStockMap = exchange.getStockMap();
    BigDecimal nvidiaAfter = afterStockMap.get("NVDA").getSalesPrice();
    BigDecimal appleAfter = afterStockMap.get("AAPL").getSalesPrice();

    assertAll(
        () -> assertNotEquals(nvidiaBefore, nvidiaAfter),
        () -> assertNotEquals(appleBefore, appleAfter)
    );
  }

  @Test
  void getGainers_ThrowsWhenLimitIsNegative() {

    assertThrows(IllegalArgumentException.class,
            () -> exchange.getGainers(-1));
  }

  @Test
  void getGainers_ThrowsWhenLimitIsGreaterThanLoserListSize() {

    assertThrows(IllegalArgumentException.class,
            () -> exchange.getGainers(7));
  }

  @Test
  void getGainers_ReturnsCorrectListWithCorrectLimit() {
    nvidiaStock.addNewSalesPrice(new BigDecimal("200.13"));
    appleStock.addNewSalesPrice(new BigDecimal("283.79"));
    microsoftStock.addNewSalesPrice(new BigDecimal("415.13"));

    List<Stock> gainers = exchange.getGainers(2);

    assertAll(
        () -> assertEquals(2, gainers.size()),
        () -> assertEquals(nvidiaStock, gainers.getFirst()),
        () -> assertEquals(appleStock, gainers.get(1))
    );
  }

  @Test
  void getLosers_ThrowsWhenLimitIsNegative() {

    assertThrows(IllegalArgumentException.class,
            () -> exchange.getLosers(-1));
  }

  @Test
  void getLosers_ThrowsWhenLimitIsGreaterThanLoserListSize() {

    assertThrows(IllegalArgumentException.class,
            () -> exchange.getLosers(7));
  }

  @Test
  void getLosers_ReturnsCorrectListWithCorrectLimit() {
    nvidiaStock.addNewSalesPrice(new BigDecimal("185.13"));
    appleStock.addNewSalesPrice(new BigDecimal("272.79"));
    microsoftStock.addNewSalesPrice(new BigDecimal("360.18"));

    List<Stock> losers = exchange.getLosers(2);

    assertAll(

            () -> assertEquals(2, losers.size()),
            () -> assertEquals(microsoftStock, losers.getFirst())
    );
  }
}