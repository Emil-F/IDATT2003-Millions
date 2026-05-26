package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.util.List;

/**
 * Immutable data transfer object for a saved transaction archive.
 *
 * <p>The save contains the serialized transactions needed to restore the
 * player's transaction history.
 *
 * @param transactions the saved transactions in the archive
 */
public record TransactionArchiveSave(
    List<TransactionSave> transactions
) {
}
