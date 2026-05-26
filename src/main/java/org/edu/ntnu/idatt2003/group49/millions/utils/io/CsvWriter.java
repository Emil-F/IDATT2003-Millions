package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;

/**
 * Utility class for writing stock data to CSV files.
 *
 * <p>The writer saves current stock data together with sector and historical price values.</p>
 */
public class CsvWriter {
  static Logger logger = Logger.getLogger(CsvWriter.class.getName());

  /**
   * Writes Stock Data to a file with the format: [symbol, company, price].
   *
   * @param path filePath.
   * @param stockMap data to be written to file.
   * @throws NullPointerException if path or stockMap is null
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
        writer.write("# Stock Save Data" + System.lineSeparator());
        writer.write(System.lineSeparator());
        writer.write("# Symbol,Company,Price,Sector" + System.lineSeparator());

        stockMap.forEach((symbol, stock) -> {
          try {
            writer.append("%s, %s, %s, %s".formatted(stock.getSymbol(), stock.getCompany(),
                stock.getSalesPrice(), stock.getSector()));
            for (BigDecimal price : stock.getHistoricalPrices()) {
              writer.append(", ").append(String.valueOf(price));
            }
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
}
