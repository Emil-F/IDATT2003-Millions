package org.edu.ntnu.idatt2003.group49.millions.view.pages.playerpage;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Stock;
import org.edu.ntnu.idatt2003.group49.millions.model.transaction.Transaction;
import org.edu.ntnu.idatt2003.group49.millions.view.ExchangeObserver;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.TableSelectionModel;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.Map;
import java.util.Objects;

/**
 * Player page view showing transaction history and player details.
 *
 * <p>The page combines the transaction archive, selected transaction details,
 * and a player information panel. It observes exchange updates to refresh displayed
 * player information.</p>
 */
public class PlayerPageView extends MillionsView implements ExchangeObserver {
  private final PlayerController playerController;
  private final TableSelectionModel<Transaction> selectionModel;
  private PlayerInfoPanel playerInfoPanel;

  /**
   * Creates a player page view.
   *
   * @param playerController the controller used to retrieve player data
   * @param selectionModel the shared transaction selection model
   * @throws NullPointerException if playerController or selectionModel is null
   */
  public PlayerPageView(PlayerController playerController, TableSelectionModel<Transaction> selectionModel)  {
    this.playerController = Objects.requireNonNull(playerController, "playerController cannot be null");
    this.selectionModel = Objects.requireNonNull(selectionModel, "selectionModel cannot be null");

    getStylesheets().add(Objects.requireNonNull(
            getClass().getResource("/styles/playerpage.css")
    ).toExternalForm());

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/filterbar.css")
    ).toExternalForm());

    getChildren().add(build());
  }

  /**
   * Builds the player page layout.
   *
   * @return the pane containing the transaction archive and side panel
   */
  @Override
  protected Pane build() {
    HBox body = new HBox();
    body.getStyleClass().add("player-page");

    Pane archiveSection = createArchiveSection();
    VBox sidePanel = createSidePanel();

    HBox.setHgrow(archiveSection, Priority.ALWAYS);

    body.getChildren().addAll(archiveSection, sidePanel);
    return body;
  }

  private Pane createArchiveSection() {
    return new TransactionArchiveView(playerController, selectionModel);
  }

  private VBox createSidePanel() {
    VBox sidePanel = new VBox();
    sidePanel.getStyleClass().add("player-side-panel");

    sidePanel.setMinWidth(300);
    sidePanel.setPrefWidth(360);
    sidePanel.setMaxWidth(420);

    playerInfoPanel = new PlayerInfoPanel(playerController);
    TransactionDetailView transactionDetailView = new TransactionDetailView(selectionModel);

    sidePanel.getChildren().addAll(playerInfoPanel, transactionDetailView);
    return sidePanel;
  }

  /**
   * Refreshes player information when the exchange state changes.
   *
   * @param stockMap the updated stock data
   * @param week the updated exchange week
   */
  @Override
  public void update(Map<String, Stock> stockMap, int week) {
    playerInfoPanel.updateInfo();
  }
}
