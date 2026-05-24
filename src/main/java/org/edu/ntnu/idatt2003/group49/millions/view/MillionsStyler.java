package org.edu.ntnu.idatt2003.group49.millions.view;

import javafx.scene.control.Labeled;

public class MillionsStyler {
  public MillionsStyler() {}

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
