package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Immutable data transfer object for saved portfolio state.
 *
 * <p>The save contains the player's owned share lots and the recorded historical
 * portfolio values used when restoring a saved game.
 *
 * @param shares the saved share lots in the portfolio
 * @param valueMap the recorded portfolio values indexed by week
 */
public record PortfolioSave(
    List<ShareSave> shares,
    Map<Integer, BigDecimal> valueMap
) {
}
