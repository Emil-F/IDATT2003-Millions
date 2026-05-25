package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVReader {
  static Logger logger = Logger.getLogger(CSVReader.class.getName());

  /**
   * Reads data from a CSV file and converts it into a List of String[]
   *
   * @param path filepath
   * @return a list of String[]
   */
  public static List<String[]> readCSV(Path path) {
    Objects.requireNonNull(path, "path is null");
    List<String[]> data = new ArrayList<>();
    try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
      String line;
      int lineNumber = 0;

      while ((line = bufferedReader.readLine()) != null) {
        lineNumber++;

        line = line.trim();

        // do stuff, e.g. print to System.out
        if (line.startsWith("#") || line.isEmpty()) {
          continue;
        }

        String[] stocksArray = line.split(",");

        data.add(stocksArray);
      }
    } catch (IOException e) {
      logger.log(Level.SEVERE, "Could not read from CSV file: ", e);
    }

    return data;
  }

  /**
   * Converts data from a CSV file to a list of Stocks.
   *
   * @param path filepath
   * @return a list of Stocks.
   */
  public static List<Stock> convertCSVToStocksList(Path path) {
    Objects.requireNonNull(path, "path is null");
    List<String[]> data = readCSV(path);
    List<Stock> stocks = new ArrayList<>();
    for (String[] stocksArray : data) {
      if (stocksArray.length < 3) {
        logger.warning("Skipping row because it has fewer than 3 columns");
        continue;
      }

      String symbol = stocksArray[0].trim();
      String company = stocksArray[1].trim();
      String price = stocksArray[2].trim();
      String sector = "-";

      if (stocksArray.length >= 4) {
        sector = stocksArray[3].trim();
      }

      try {
        stocks.add(new Stock(symbol, company, new BigDecimal(price), sector));
      } catch (NumberFormatException e) {
        logger.warning("Invalid price for stock " + symbol + ": " + price);
      }

    }
    return stocks;
  }

  public static List<Stock> readStocks(Path path) throws IOException {
    List<String> lines = Files.readAllLines(path);

    boolean hasSectorColumn = false;
    List<Stock> stocks = new ArrayList<>();

    for (String line : lines) {
      if (line.isBlank()) {
        continue;
      }

      if (line.startsWith("#")) {
        continue;
      }

      String lowerLine = line.toLowerCase();

      if (lowerLine.startsWith("symbol,company")) {
        hasSectorColumn = lowerLine.contains("sector");
        continue;
      }

      Stock stock = parseStockLine(line);

      if (stock != null) {
        stocks.add(stock);
      }
    }

    return stocks;
  }

  public static Stock parseStockLine(String line) {
    String[] columns = line.split(",");

    if (columns.length < 3) {
      throw new IllegalArgumentException("Invalid stock line: " + line);
    }

    String symbol = columns[0].trim();
    String company = columns[1].trim();
    String startPrice = columns[2].trim();

    String sector = "-";

    if (columns.length >= 4) {
      sector = columns[3].trim();
    }

    try {
      Stock stock = new Stock(symbol, company, new BigDecimal(startPrice), sector);
      List<BigDecimal> prices = new ArrayList<>();
      prices.add(new BigDecimal(startPrice));

      // Only relevant if you later support:
      // symbol, company, price, sector, week1, week2, week3...
      for (int i = 4; i < columns.length; i++) {
        prices.add(new BigDecimal(columns[i].trim()));
      }

      stock.setPrices(prices);

      return stock;
    } catch (NumberFormatException e) {
      logger.warning("Invalid price for stock " + symbol + ": " + startPrice);
      return null;
    }
  }
}
