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

public abstract class Popup extends MillionsView {
  private final BorderPane popupPane = new BorderPane();
  private final Label titleLabel = new Label();
  private final Button exitButton = new Button("X");

  public Popup(String title) {
    getStylesheets().add(Objects.requireNonNull(
      getClass().getResource("/styles/popup.css")
    ).toExternalForm());

    this.titleLabel.setText(title);

    titleLabel.getStyleClass().add("title-label");
    exitButton.getStyleClass().addAll("button-reset", "exit-button");

    getStyleClass().add("popup-overlay");
    hide();

    exitButton.setOnAction(e -> {
      hide();
    });
  }

  protected final void initializePopup() {
    getChildren().add(build());
  }

  @Override
  protected Pane build() {
    popupPane.getStyleClass().add("popup");

    setPopupSize(300, 350);

    popupPane.setTop(createPopupControls());
    popupPane.setCenter(createContent());

    return popupPane;
  }

  protected abstract Node createContent();

  protected void setContent(Node content) {
    popupPane.setCenter(content);
  }

  protected void setTitle(String title) {
    this.titleLabel.setText(title);
  }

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

  public void hide() {
    setVisible(false);
    setManaged(false);
  }

  protected void showError(String message, Label errorLabel) {
    errorLabel.setText(message);
    errorLabel.setVisible(true);
    errorLabel.setManaged(true);
  }

  protected void hideError(Label errorLabel) {
    errorLabel.setVisible(false);
    errorLabel.setManaged(true);
  }
}
