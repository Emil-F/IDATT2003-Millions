package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.util.List;

public record TransactionArchiveSave(
  List<TransactionSave> transactions
) {
}
