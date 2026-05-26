package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * File handler for reading and writing stock data in CSV format.
 *
 * <p>The handler delegates parsing and writing to {@link CSVReader} and {@link CSVWriter}.</p>
 */
public class CSVFileHandler implements MillionsCSVFileHandler {
  static Logger logger = Logger.getLogger(CSVFileHandler.class.getName());

  /**
   * Reads stocks from the given CSV file.
   *
   * @param path the path to the CSV file
   * @return the stocks read from the file, or null if the file could not be read
   * @throws NullPointerException if path is null
   */
  @Override
  public List<Stock> readStocks(Path path) {
    try {
      return CSVReader.readStocks(path);
    } catch (IOException e) {
      logger.severe("Could not read stocks. " + e.getMessage());
      return null;
    }
  }

  /**
   * Saves stock data to the given CSV file.
   *
   * @param path the file path to write to
   * @param stockMap the stocks to save, indexed by symbol
   * @throws NullPointerException if path or stockMap is null
   */
  @Override
  public void saveStockData(Path path, Map<String, Stock> stockMap) {
    CSVWriter.writeStockDataToFile(path, stockMap);
  }
}
