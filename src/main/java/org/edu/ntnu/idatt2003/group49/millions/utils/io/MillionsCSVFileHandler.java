package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Defines operations for reading and writing stock data in CSV format.
 */
public interface MillionsCSVFileHandler {
  /**
   * Reads stocks from the given CSV file.
   *
   * @param path the path to the CSV file
   * @return the stocks read from the file, or null if the file could not be read
   * @throws NullPointerException if path is null
   */
  List<Stock> readStocks(Path path);

  /**
   * Saves stock data to the given CSV file.
   *
   * @param path the file path to write to
   * @param stockMap the stocks to save, indexed by symbol
   * @throws NullPointerException if path or stockMap is null
   */
  void saveStockData(Path path, Map<String, Stock> stockMap);
}


