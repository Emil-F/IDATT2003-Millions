package org.edu.ntnu.idatt2003.group49.millions.view.pages.dashboard;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.edu.ntnu.idatt2003.group49.millions.controller.PlayerController;
import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsTable.MillionsTable;

import java.util.Objects;

/**
 * Dashboard component for displaying the player's owned shares.
 *
 * <p>The component wraps a shares table with a section title and initializes the table
 * with the player's current owned shares.</p>
 */
public class OwnedShares extends MillionsView {
  private final PlayerController playerController;
  private final MillionsTable<Share> table;

  /**
   * Creates an owned-shares component with the given player controller and table.
   *
   * @param playerController the controller used to retrieve owned shares
   * @param table the table used to display the owned shares
   * @throws NullPointerException if playerController or table is null
   */
  public OwnedShares(PlayerController playerController, MillionsTable<Share> table) {
    this.playerController = Objects.requireNonNull(playerController, "playerController cannot be null");
    this.table = Objects.requireNonNull(table, "table cannot be null");

    getStylesheets().add(Objects.requireNonNull(
        getClass().getResource("/styles/dashboard.css"),
        "dashboard stylesheet not found"
    ).toExternalForm());

    getChildren().add(build());
  }

  /**
   * Builds the owned-shares section.
   *
   * @return the pane containing the section title and shares table
   */
  @Override
  protected Pane build() {
    Label ownedSharesLabel = new Label("Owned Shares");
    ownedSharesLabel.getStyleClass().add("owned-shares-label");

    HBox title = new HBox(ownedSharesLabel);
    title.getStyleClass().add("owned-shares-title");

    table.setItems(playerController.getOwnedShares());

    VBox vBox = new VBox(title, table);
    vBox.getStyleClass().add("owned-shares");
    vBox.setSpacing(5);

    return vBox;
  }
}
