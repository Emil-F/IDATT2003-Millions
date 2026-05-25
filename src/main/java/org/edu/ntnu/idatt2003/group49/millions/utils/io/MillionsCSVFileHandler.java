package org.edu.ntnu.idatt2003.group49.millions.utils.io;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.saves.GameSave;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface MillionsCSVFileHandler {
  List<Stock> readStocks(Path path);
  void saveStockData(Path path, Map<String, Stock> stockMap);
}


