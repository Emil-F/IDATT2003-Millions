package org.edu.ntnu.idatt2003.group49.millions.service;

import org.edu.ntnu.idatt2003.group49.millions.model.GameSession;
import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;
import org.edu.ntnu.idatt2003.group49.millions.model.endgame.GameSummary;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Exchange;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.model.player.Player;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Coordinates the process of ending an active game.
 *
 * <p>The service liquidates all shares owned by the player by using the existing
 * {@link Exchange#sell(String, BigDecimal, Player)} transaction flow. This keeps
 * portfolio updates, player money updates and transaction history in one place,
 * instead of duplicating sale logic here.</p>
 */
public class EndGameService {

  /**
   * Ends the given game session by selling all owned shares and creating a final summary.
   *
   * @param session the active game session to finish
   * @return an immutable summary of the finished game
   * @throws NullPointerException if session is null
   */
  public GameSummary finishGame(GameSession session) {
    Objects.requireNonNull(session, "session cannot be null");

    Player player = session.getPlayer();
    Exchange exchange = session.getExchange();

    liquidatePortfolio(player, exchange);

    return createSummary(player, exchange);
  }

  /**
   * Sells every share in the player's portfolio through the exchange.
   *
   * <p>The method first copies and groups the portfolio contents before selling,
   * so the portfolio can safely be modified by sale transactions without causing
   * concurrent modification errors.</p>
   *
   * @param player the player whose portfolio should be liquidated
   * @param exchange the exchange used to perform sale transactions
   */
  private void liquidatePortfolio(Player player, Exchange exchange) {
    List<Share> sharesToSell = new ArrayList<>(player.getPortfolio().getShares());

    Map<String, BigDecimal> quantitiesBySymbol = sharesToSell.stream()
        .collect(Collectors.groupingBy(
            share -> share.getStock().getSymbol(),
            Collectors.reducing(
                BigDecimal.ZERO,
                Share::getQuantity,
                BigDecimal::add
            )
        ));

    quantitiesBySymbol.forEach((symbol, quantity) ->
        exchange.sell(symbol, quantity, player)
    );
  }

  /**
   * Creates a snapshot of the finished game after liquidation is complete.
   *
   * @param player the finished game's player
   * @param exchange the finished game's exchange
   * @return a summary containing final cash, net worth, profit and game metadata
   */
  private GameSummary createSummary(Player player, Exchange exchange) {
    BigDecimal startingMoney = player.getStartingMoney();
    BigDecimal finalCash = player.getMoney();
    BigDecimal finalNetWorth = player.getNetWorth();
    BigDecimal profitLoss = finalNetWorth.subtract(startingMoney);
    BigDecimal profitLossPercent = ChangeCalculator.calculatePercentageChange(
        startingMoney,
        finalNetWorth
    );

    return new GameSummary(
        player.getName(),
        startingMoney,
        finalCash,
        finalNetWorth,
        profitLoss,
        profitLossPercent,
        player.getStatus(),
        exchange.getWeek(),
        player.getTransactionArchive().getAllTransactions().size()
    );
  }


}
