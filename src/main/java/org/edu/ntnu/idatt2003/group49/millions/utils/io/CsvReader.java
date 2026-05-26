package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

/**
 * Utility class for reading stock data from CSV files.
 *
 * <p>The reader supports the stock CSV formats used by the application:
 * {@code symbol,company,price}, {@code symbol,company,price,sector}, and saved
 * game stock data with additional historical price columns. Blank lines and
 * comment lines starting with {@code #} are ignored. Rows with missing,
 * non-numeric, or non-positive prices are skipped because {@link Stock}
 * requires a positive sales price.
 *
 * <p>The parser keeps only the first valid row for each stock symbol. This
 * ensures the returned list can be used to create an exchange, where stock
 * symbols must be unique.
 */
public class CsvReader {
  static Logger logger = Logger.getLogger(CsvReader.class.getName());

  private CsvReader() {
  }

  /**
   * Reads raw CSV rows from the given file.
   *
   * <p>Blank lines and comment lines starting with {@code #} are skipped. The
   * remaining lines are split on commas and returned as column arrays. This
   * method does not interpret or validate stock data.
   *
   * @param path the path to the CSV file
   * @return the non-comment CSV rows split into column arrays
   * @throws NullPointerException if {@code path} is {@code null}
   */
  public static List<String[]> readCsv(Path path) {
    Objects.requireNonNull(path, "path is null");
    List<String[]> data = new ArrayList<>();
    try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
      String line;

      while ((line = bufferedReader.readLine()) != null) {
        line = line.trim();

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
   * Reads stock data from a CSV file and converts valid rows to stocks.
   *
   * <p>This method is retained for compatibility with older code and tests. It
   * uses the same parsing rules as {@link #readStocks(Path)}, but delegates file
   * reading to {@link #readCsv(Path)}, which logs {@link IOException}s instead
   * of throwing them.
   *
   * @param path the path to the CSV file
   * @return valid stocks from the file, with duplicate symbols removed
   * @throws NullPointerException if {@code path} is {@code null}
   */
  public static List<Stock> convertCsvToStocksList(Path path) {
    Objects.requireNonNull(path, "path is null");
    Map<String, Stock> stocks = new LinkedHashMap<>();
    for (String[] stocksArray : readCsv(path)) {
      Stock stock = parseStockColumns(stocksArray);
      if (stock != null) {
        addIfSymbolIsUnique(stocks, stock);
      }
    }
    return new ArrayList<>(stocks.values());
  }

  /**
   * Reads stock data from a CSV file and converts valid rows to stocks.
   *
   * <p>Supported row formats are {@code symbol,company,price},
   * {@code symbol,company,price,sector}, and
   * {@code symbol,company,price,sector,historicalPrice...}. If the fourth
   * column is numeric, it is treated as the first historical price and the
   * sector defaults to {@code "-"}.
   *
   * <p>Rows with invalid prices are skipped. Duplicate symbols are skipped after
   * the first valid occurrence so the returned list can be passed directly to an
   * exchange.
   *
   * @param path the path to the CSV file
   * @return valid stocks from the file, with duplicate symbols removed
   * @throws IOException if the file cannot be read
   * @throws NullPointerException if {@code path} is {@code null}
   */
  public static List<Stock> readStocks(Path path) throws IOException {
    Objects.requireNonNull(path, "path is null");
    List<String> lines = Files.readAllLines(path);

    Map<String, Stock> stocks = new LinkedHashMap<>();

    for (String line : lines) {
      line = line.trim();

      if (line.isBlank() || line.startsWith("#")) {
        continue;
      }

      if (isHeaderLine(line)) {
        continue;
      }

      Stock stock = parseStockLine(line);

      if (stock != null) {
        addIfSymbolIsUnique(stocks, stock);
      }
    }

    return new ArrayList<>(stocks.values());
  }

  /**
   * Parses a single CSV row into a stock.
   *
   * <p>The accepted row formats are the same as for {@link #readStocks(Path)}.
   * The method returns {@code null} when the row has too few columns or contains
   * a missing, non-numeric, or non-positive price.
   *
   * @param line the CSV row to parse
   * @return a stock parsed from the row, or {@code null} if the row should be skipped
   * @throws NullPointerException if {@code line} is {@code null}
   * @throws IllegalArgumentException if the row contains a blank symbol or company name
   */
  public static Stock parseStockLine(String line) {
    Objects.requireNonNull(line, "line is null");
    return parseStockColumns(line.split(","));
  }

  private static Stock parseStockColumns(String[] columns) {
    Objects.requireNonNull(columns, "columns is null");

    if (columns.length < 3) {
      logger.warning("Skipping row because it has fewer than 3 columns");
      return null;
    }

    String symbol = columns[0].trim();
    String company = columns[1].trim();
    String startPrice = columns[2].trim();

    String sector = "-";
    int firstHistoricalPriceColumn = 3;

    if (columns.length >= 4 && isPositiveDecimal(columns[3].trim())) {
      sector = columns[3].trim();
      firstHistoricalPriceColumn = 4;
    }

    if (isPositiveDecimal(startPrice)) {
      logger.fine("Skipping stock " + symbol + " because price is missing or invalid: "
          + startPrice);
      return null;
    }

    try {
      List<BigDecimal> prices = new ArrayList<>();
      prices.add(new BigDecimal(startPrice));

      for (int i = firstHistoricalPriceColumn; i < columns.length; i++) {
        String historicalPrice = columns[i].trim();
        if (isPositiveDecimal(historicalPrice)) {
          logger.fine("Skipping stock " + symbol + " because price history contains invalid value: "
              + historicalPrice);
          return null;
        }
        prices.add(new BigDecimal(historicalPrice));
      }

      Stock stock = new Stock(symbol, company, prices.getFirst(), sector);
      stock.setPrices(prices);

      return stock;
    } catch (NumberFormatException e) {
      logger.warning("Invalid price for stock " + symbol + ": " + startPrice);
      return null;
    }
  }

  private static boolean isHeaderLine(String line) {
    String[] columns = line.toLowerCase().split(",");

    if (columns.length < 3) {
      return false;
    }

    return columns[0].trim().equals("symbol") && columns[2].trim().equals("price");
  }

  private static boolean isPositiveDecimal(String value) {
    try {
      return new BigDecimal(value).compareTo(BigDecimal.ZERO) <= 0;
    } catch (NumberFormatException e) {
      return true;
    }
  }

  private static void addIfSymbolIsUnique(Map<String, Stock> stocks, Stock stock) {
    if (stocks.containsKey(stock.getSymbol())) {
      logger.fine("Skipping duplicate stock symbol: " + stock.getSymbol());
      return;
    }

    stocks.put(stock.getSymbol(), stock);
  }
}
