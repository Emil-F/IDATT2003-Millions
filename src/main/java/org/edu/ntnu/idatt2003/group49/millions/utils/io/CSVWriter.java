package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVWriter {
  private final static Logger logger = Logger.getLogger(CSVWriter.class.getName());

  /**
   * Writes Stock Data to a file with the format: [symbol, company, price].
   *
   * @param path filePath.
   * @param stockMap data to be written to file.
   */
  public static void writeStockDataToFile(Path path, Map<String, Stock> stockMap) {
    Objects.requireNonNull(path, "path is null");
    Objects.requireNonNull(stockMap, "stockMap is null");

    try {
      Path parentFolder = path.getParent();

      if (parentFolder != null) {
        Files.createDirectories(parentFolder);
      }

      try (Writer writer = Files.newBufferedWriter(path)) {
        writer.write("# Stock Data" + System.lineSeparator());
        writer.write("# Symbol,Company,Price" + System.lineSeparator());
        writer.write(System.lineSeparator());

        stockMap.forEach((symbol, stock) -> {
          try {
              writer.append("%s, %s, %s".formatted(stock.getSymbol(), stock.getCompany(), stock.getSalesPrice()));
              writer.append(System.lineSeparator());
          } catch (IOException e) {
              throw new RuntimeException(e);
          }
        });
      } catch (IOException e) {
        logger.log(Level.SEVERE, "Could not write to file: ", e);
      }
    } catch (IOException e) {
      logger.log(Level.SEVERE, "Could not write to file: ", e);
    }
  }

  public static void appendStockPricesToFile(Path path, Map<String, Stock> stockMap) {
    Objects.requireNonNull(path, "path is null");
    Objects.requireNonNull(stockMap, "stockData is null");

    try {
      Path parentFolder = path.getParent();

      if (parentFolder != null) {
        Files.createDirectories(parentFolder);
      }

      if (!Files.exists(path)) {
        writeStockDataToFile(path, stockMap);
        return;
      }
      try {

        List<String> lines = Files.readAllLines(path);

        for(int i = 0; i < lines.size(); i++) {
          if (lines.get(i).startsWith("#") || lines.get(i).isBlank()) {
            continue;
          }

          try {
            String[] columns = lines.get(i).split(",");
            for(int index = 0; index < stockMap.get(columns[0]).getHistoricalPrices().size(); index++) {
              lines.set(i, lines.get(i) + ", " + stockMap.get(columns[0]).getHistoricalPrices().get(index));
            }
          } catch (NumberFormatException e) {
            logger.warning("Invalid price for stock ");
          }
        }

        Files.write(path, lines);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
