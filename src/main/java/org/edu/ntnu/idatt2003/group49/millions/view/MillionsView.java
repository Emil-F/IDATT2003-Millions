package org.edu.ntnu.idatt2003.group49.millions.view;

import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

/**
 * Abstract base class for custom views in the Millions application.
 *
 * <p>Subclasses extend this class to build reusable JavaFX view components with a shared
 * base type.</p>
 */
public abstract class MillionsView extends StackPane {
  /**
   * Builds the JavaFX content for this view.
   *
   * @return the root pane for the view content
   */
  protected abstract Pane build();
}
