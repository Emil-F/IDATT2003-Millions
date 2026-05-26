package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CSVReaderTest {

  @Test
  void readCSVFile_throwsWhenPathIsNull() {
    assertThrows(NullPointerException.class, () -> CSVReader.readCSV(null));
  }

  @Test
  void convertCSVFileToStocksList_readsAllStocksFrom() {
    List<Stock> data = CSVReader.convertCSVToStocksList(Path.of("src/main/resources/exchanges/sp500.csv"));
    assertEquals(503, data.size());
  }

  @Test
  void convertCSVFileToStocksList_setsDashSectorWhenCsvHasNoSector() {
    List<Stock> data = CSVReader.convertCSVToStocksList(Path.of("src/main/resources/exchanges/sp500.csv"));

    assertEquals("-", data.getFirst().getSector());
  }

  @Test
  void convertCSVFileToStocksList_readsSectorWhenCsvHasSector() {
    List<Stock> data = CSVReader.convertCSVToStocksList(Path.of("src/main/resources/exchanges/nasdaq.csv"));

    Stock nvidia = data.getFirst();

    assertEquals("NVDA", nvidia.getSymbol());
    assertEquals("Technology", nvidia.getSector());
  }

  @Test
  void convertCSVFileToStocksList_skipsRowsWithInvalidPrice() {
    List<Stock> data = assertDoesNotThrow(() ->
        CSVReader.convertCSVToStocksList(Path.of("src/main/resources/exchanges/nasdaq.csv"))
    );

    assertEquals(3300, data.size());
  }

  @Test
  void readStocks_readsSp500File() throws Exception {
    List<Stock> data = CSVReader.readStocks(Path.of("src/main/resources/exchanges/sp500.csv"));

    assertEquals(503, data.size());
    assertEquals("-", data.getFirst().getSector());
  }

  @Test
  void readStocks_readsNasdaqFileWithSectors() throws Exception {
    List<Stock> data = CSVReader.readStocks(Path.of("src/main/resources/exchanges/nasdaq.csv"));

    Stock nvidia = data.getFirst();

    assertEquals(3300, data.size());
    assertEquals("NVDA", nvidia.getSymbol());
    assertEquals("Technology", nvidia.getSector());
  }

  @Test
  void readStocks_returnsUniqueSymbolsThatCanCreateExchange() throws Exception {
    List<Stock> data = CSVReader.readStocks(Path.of("src/main/resources/exchanges/nasdaq.csv"));

    assertDoesNotThrow(() -> new Exchange("Nasdaq", data));
  }

  @Test
  void parseStockLine_skipsRowsWithMissingPrice() {
    Stock stock = CSVReader.parseStockLine("TACH,Titan Acquisition Corp,-,Financials");

    assertNull(stock);
  }

  @Test
  void parseStockLine_readsHistoricalPricesWhenCsvHasNoSector() {
    Stock stock = CSVReader.parseStockLine("TEST,Test Company,10.00,11.00,12.00");

    assertNotNull(stock);
    assertEquals("-", stock.getSector());
    assertEquals(new BigDecimal("12.00"), stock.getSalesPrice());
    assertEquals(3, stock.getHistoricalPrices().size());
  }

}
