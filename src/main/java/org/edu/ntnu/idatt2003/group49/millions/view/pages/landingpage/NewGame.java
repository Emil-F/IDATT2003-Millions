package org.edu.ntnu.idatt2003.group49.millions.view.pages.landingpage;

import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import org.edu.ntnu.idatt2003.group49.millions.config.PreDefinedExchanges;
import org.edu.ntnu.idatt2003.group49.millions.controller.GameController;
import org.edu.ntnu.idatt2003.group49.millions.controller.Navigator;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;
import org.edu.ntnu.idatt2003.group49.millions.view.helper.ViewUtils;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Landing-page subview for starting a new game.
 *
 * <p>The view collects player name, starting capital, and exchange data source,
 * validates the input, and asks the game controller to start a new session.</p>
 */
public class NewGame extends MillionsView {
  private final Navigator navigator;
  private final GameController gameController;

  private BigDecimal selectedStartingMoney;
  private Path selectedCsvPath;

  /**
   * Creates a new-game view.
   *
   * @param navigator the navigator used to return to the landing page or open the dashboard
   * @param gameController the controller used to start a new game
   * @throws NullPointerException if navigator or gameController is null
   */
  public NewGame(Navigator navigator, GameController gameController) {
    this.navigator = Objects.requireNonNull(navigator, "navigator cannot be null");
    this.gameController = Objects.requireNonNull(gameController, "gameController cannot be null");

    getChildren().add(build());
  }

  /**
   * Builds the new-game form.
   *
   * @return the pane containing the new-game input form
   */
  @Override
  protected Pane build() {
    StackPane overlay = new StackPane();
    overlay.getStyleClass().add("landing-overlay");

    VBox form = new VBox();
    form.getStyleClass().add("new-game-form");

    Label title = new Label("New Game");
    title.getStyleClass().add("landing-title");

    TextField nameField = new TextField();
    nameField.getStyleClass().add("landing-input");
    nameField.setPromptText("Name");

    Label capitalLabel = new Label("Start capital");
    capitalLabel.getStyleClass().add("landing-label");

    TextField customCapitalField = new TextField();
    customCapitalField.getStyleClass().add("landing-input");
    customCapitalField.setPromptText("custom amount");

    ToggleGroup capitalGroup = new ToggleGroup();
    HBox capitalChoices = createCapitalChoices(capitalGroup, customCapitalField);

    customCapitalField.textProperty().addListener((observable, oldValue, newValue) -> {
      if (!newValue.isBlank()) {
        capitalGroup.selectToggle(null);
        selectedStartingMoney = null;
      }
    });

    Label csvLabel = new Label("Choose exchange");
    csvLabel.getStyleClass().add("landing-label");

    Label selectedCSVLabel = new Label("No CSV file selected");
    selectedCSVLabel.getStyleClass().add("landing-label");

    ComboBox<String> csvDropdown = createPredefinedCSVDropdown(selectedCSVLabel);
    Button chooseCSVBtn = createChooseCsvButton(selectedCSVLabel, csvDropdown);

    HBox csvSelector = new HBox();
    csvSelector.getStyleClass().add("csv-selector");
    csvSelector.getChildren().addAll(csvDropdown, chooseCSVBtn);

    Label errorLabel = new Label();
    errorLabel.getStyleClass().add("landing-error");

    Button continueBtn = LandingPageView.createMenuButton("Start Game");
    continueBtn.setOnAction(event -> handleStartGame(nameField, customCapitalField, errorLabel));

    Button backButton = LandingPageView.createBackButton();
    backButton.setOnAction(e -> navigator.goToLandingPage());

    form.getChildren().addAll(
      title,
      nameField,
      capitalLabel,
      capitalChoices,
      customCapitalField,
      csvLabel,
      csvSelector,
      selectedCSVLabel,
      errorLabel,
      continueBtn,
      backButton
    );

    errorLabel.setText("");
    overlay.getChildren().add(form);
    return overlay;
  }

  private ToggleButton createCapitalButton(String text, BigDecimal amount, ToggleGroup group, TextField customCapitalField) {
    ToggleButton button = new ToggleButton(text);
    button.getStyleClass().add("capital-button");
    button.setToggleGroup(group);

    button.setOnAction(event -> {
      if (button.isSelected()) {
        selectedStartingMoney = amount;
        customCapitalField.clear();
      } else {
        selectedStartingMoney = null;
      }
    });

    return button;
  }

  private HBox createCapitalChoices(ToggleGroup capitalGroup, TextField customCapitalField) {
    HBox capitalChoices = new HBox();
    capitalChoices.getStyleClass().add("capital-choices");

    ToggleButton capital1 = createCapitalButton(
        ViewUtils.formatNumber(new BigDecimal("10000")),
        new BigDecimal("10000"),
        capitalGroup,
        customCapitalField
    );

    ToggleButton capital2 = createCapitalButton(
        ViewUtils.formatNumber(new BigDecimal("100000")),
        new BigDecimal("100000"),
        capitalGroup,
        customCapitalField
    );

    ToggleButton capital3 = createCapitalButton(
        ViewUtils.formatNumber(new BigDecimal("1000000")),
        new BigDecimal("1000000"),
        capitalGroup,
        customCapitalField
    );

    capitalChoices.getChildren().addAll(
      capital1,
      capital2,
      capital3
    );

    return capitalChoices;
  }

  private BigDecimal getStartingMoney(TextField customCapitalField) {
    String customAmount = customCapitalField.getText().trim();

    if (!customAmount.isBlank()) {
      try {
        return new BigDecimal(customAmount);
      } catch (NumberFormatException e) {
        return null;
      }
    }

    return selectedStartingMoney;
  }

  private Button createChooseCsvButton(Label selectedCsvLabel, ComboBox<String> csvDropdown) {
    ImageView folderIcon = new ImageView(
      new Image(Objects.requireNonNull(getClass().getResource("/images/folder.png")).toExternalForm())
    );
    folderIcon.setFitWidth(24);
    folderIcon.setFitHeight(24);
    folderIcon.setPreserveRatio(true);

    Button button = new Button();
    button.setGraphic(folderIcon);
    button.getStyleClass().add("csv-icon-button");

    Tooltip tooltip = new Tooltip("Choose CSV file");
    tooltip.setShowDelay(Duration.millis(50));
    tooltip.setHideDelay(Duration.millis(100));
    button.setTooltip(tooltip);

    button.setOnAction(event -> {
      FileChooser fileChooser = new FileChooser();
      fileChooser.setTitle("Choose CSV file");
      fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("CSV files", "*.csv")
      );

      File selectedFile = fileChooser.showOpenDialog(getScene().getWindow());

      if (selectedFile != null) {
        csvDropdown.getSelectionModel().clearSelection();
        selectedCsvPath = selectedFile.toPath();
        selectedCsvLabel.setText("Selected: " + selectedFile.getName());
      }
    });

    return button;
  }

  private ComboBox<String> createPredefinedCSVDropdown(Label selectedCSVLabel) {
    ComboBox<String> csvDropdown = new ComboBox<>();
    csvDropdown.getItems().addAll(PreDefinedExchanges.FILES.keySet());
    csvDropdown.setPromptText("Select exchange");
    csvDropdown.getStyleClass().add("csv-dropdown");

    csvDropdown.setOnAction(event -> {
      String selectedCSV = csvDropdown.getValue();

      if (selectedCSV != null) {
        selectedCsvPath = PreDefinedExchanges.FILES.get(selectedCSV);
        selectedCSVLabel.setText("Selected: " + selectedCSV);
      }
    });

    return csvDropdown;
  }

  private void handleStartGame(
    TextField nameField,
    TextField customCapitalField,
    Label errorLabel
  ) {
    String name = nameField.getText().trim();

    if (name.isBlank()) {
      errorLabel.setText("Name cannot be empty");
      return;
    }

    BigDecimal startingMoney = getStartingMoney(customCapitalField);

    if (startingMoney == null) {
      errorLabel.setText("Choose a start capital or enter a custom amount");
      return;
    }

    if (startingMoney.compareTo(BigDecimal.ZERO) <= 0) {
      errorLabel.setText("Start capital must be greater than zero");
      return;
    }

    if (selectedCsvPath == null) {
      errorLabel.setText("Choose an exchange");
      return;
    }

    errorLabel.setText("");

    Optional<String> error = gameController.startNewGame(name, startingMoney, selectedCsvPath);

    if (error.isPresent()) {
      errorLabel.setText(error.get());
      return;
    }

    navigator.goToDashboard();
  }
}
