package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class CSVFileHandler implements MillionsCSVFileHandler {
  static Logger logger = Logger.getLogger(CSVFileHandler.class.getName());

  @Override
  public List<Stock> readStocks(Path path) {
    try {
      return CSVReader.readStocks(path);
    } catch (IOException e) {
      logger.severe("Could not read stocks. " + e.getMessage());
      return null;
    }
  }

  @Override
  public void saveStockData(Path path, Map<String, Stock> stockMap) {
    CSVWriter.writeStockDataToFile(path, stockMap);
  }
}
