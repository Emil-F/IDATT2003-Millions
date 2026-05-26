package org.edu.ntnu.idatt2003.group49.millions.view;

import javafx.scene.control.Labeled;

/**
 * Utility class for applying shared styling to view components.
 */
public class MillionsStyler {
  private MillionsStyler() {}

  /**
   * Updates a labeled component with percentage change text and matching style class.
   *
   * <p>The method removes existing change style classes and applies positive, negative,
   * or zero styling based on the given change value.</p>
   *
   * @param change the percentage change to display
   * @param changeLabel the labeled component to update
   * @throws NullPointerException if changeLabel is null
   */
  public static void updateChangeStyle(Double change, Labeled changeLabel) {
    changeLabel.getStyleClass().removeAll("positive-change", "negative-change", "zero-change");

    if (change > 0) {
      changeLabel.setText("+" + change + "%");
      changeLabel.getStyleClass().add("positive-change");
    }
    else if (change < 0) {
      changeLabel.setText(change + "%");
      changeLabel.getStyleClass().add("negative-change");
    }
    else {
      changeLabel.setText(change + "%");
      changeLabel.getStyleClass().add("zero-change");
    }
  }
}
