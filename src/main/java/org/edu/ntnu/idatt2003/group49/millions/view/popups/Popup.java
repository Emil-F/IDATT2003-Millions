package org.edu.ntnu.idatt2003.group49.millions.view.popups;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

import java.util.Objects;

/**
 * Abstract base class for custom popup overlays.
 *
 * <p>The popup provides shared title controls, close behavior, sizing, content placement,
 * and helper methods for showing validation errors.</p>
 */
public abstract class Popup extends MillionsView {
  private final BorderPane popupPane = new BorderPane();
  private final Label titleLabel = new Label();
  private final Button exitButton = new Button("X");

  /**
   * Creates a popup with the given title.
   *
   * @param title the popup title
   * @throws NullPointerException if title is null
   */
  protected Popup(String title) {
    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/popup.css"),
      "popup stylesheet not found"
    ).toExternalForm());

    this.titleLabel.setText(Objects.requireNonNull(title, "title cannot be null"));

    titleLabel.getStyleClass().add("title-label");
    exitButton.getStyleClass().addAll("button-reset", "exit-button");

    getStyleClass().add("popup-overlay");
    hide();

    exitButton.setOnAction(e -> {
      hide();
    });
  }

  /**
   * Initializes the popup layout and adds it to this view.
   */
  protected final void initializePopup() {
    getChildren().add(build());
  }

  /**
   * Builds the popup layout.
   *
   * @return the pane containing the popup controls and content
   */
  @Override
  protected Pane build() {
    popupPane.getStyleClass().add("popup");

    setPopupSize(600, 350);

    popupPane.setTop(createPopupControls());
    popupPane.setCenter(createContent());

    return popupPane;
  }

  /**
   * Creates the popup-specific content shown in the center of the popup.
   *
   * @return the popup content
   */
  protected abstract Node createContent();

  /**
   * Replaces the popup content.
   *
   * @param content the content to show in the popup
   * @throws NullPointerException if content is null
   */
  protected void setContent(Node content) {
    popupPane.setCenter(Objects.requireNonNull(content, "content cannot be null"));
  }

  /**
   * Updates the popup title.
   *
   * @param title the title to display
   * @throws NullPointerException if title is null
   */
  protected void setTitle(String title) {
    this.titleLabel.setText(Objects.requireNonNull(title, "title cannot be null"));
  }

  /**
   * Sets the maximum popup size.
   *
   * @param width the maximum popup width
   * @param height the maximum popup height
   */
  protected void setPopupSize(int width, int height) {
    popupPane.setMaxWidth(width);
    popupPane.setMaxHeight(height);
  }

  private HBox createPopupControls() {
    HBox popupControls = new HBox(titleLabel, exitButton);
    popupControls.getStyleClass().add("controls");

    titleLabel.setMaxWidth(Double.MAX_VALUE);
    titleLabel.setMaxHeight(Double.MAX_VALUE);

    HBox.setHgrow(titleLabel, Priority.ALWAYS);

    return popupControls;
  }

  /**
   * Hides the popup and removes it from layout calculations.
   */
  public void hide() {
    setVisible(false);
    setManaged(false);
  }

  /**
   * Displays an error message in the given error label.
   *
   * @param message the error message to display
   * @param errorLabel the label used to display the error
   * @throws NullPointerException if message or errorLabel is null
   */
  protected void showError(String message, Label errorLabel) {
    Objects.requireNonNull(errorLabel, "errorLabel cannot be null");
    errorLabel.setText(Objects.requireNonNull(message, "message cannot be null"));
    errorLabel.setVisible(true);
    errorLabel.setManaged(true);
  }

  /**
   * Hides the given error label.
   *
   * @param errorLabel the error label to hide
   * @throws NullPointerException if errorLabel is null
   */
  protected void hideError(Label errorLabel) {
    Objects.requireNonNull(errorLabel, "errorLabel cannot be null");
    errorLabel.setVisible(false);
    errorLabel.setManaged(false);
  }
}
