package org.edu.ntnu.idatt2003.group49.millions.view.MillionsChart;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import javafx.geometry.Side;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.edu.ntnu.idatt2003.group49.millions.config.TimeConstants;
import org.edu.ntnu.idatt2003.group49.millions.view.MillionsView;

/**
 * JavaFX chart view for displaying time-series values.
 *
 * <p>The chart supports selectable time ranges and manages its own axes, data series,
 * and range-filter buttons.</p>
 */
public class MillionsChart extends MillionsView {
  private final Logger logger = Logger.getLogger(MillionsChart.class.getName());
  private AreaChart<Number, Number> chart;
  private final XYChart.Series<Number, Number> series;
  private NumberAxis axisX;
  private NumberAxis axisY;
  private ChartMode chartMode = ChartMode.MAX;

  private double startPosX = 1;

  private List<Button> filterButtons;

  /**
   * Creates an empty chart with filter controls and chart styling.
   */
  public MillionsChart() {
    getStylesheets().add(Objects.requireNonNull(
         getClass().getResource("/styles/chart.css")
    ).toExternalForm());

    this.series = new XYChart.Series<>();

    getChildren().add(build());
  }

  /**
   * Builds the chart view content.
   *
   * @return the pane containing the chart controls and chart
   */
  @Override
  protected Pane build() {
    VBox chartContainer = new VBox(filters(), createChart());
    chartContainer.getStyleClass().add("chart-container");

    return chartContainer;
  }

  /**
   * Sets the first x-axis value shown when the chart is in max range mode.
   *
   * @param x the starting x-axis value
   * @throws IllegalArgumentException if x is not finite or is less than 1
   */
  public void setStartPosX(double x) {
    if (Double.isNaN(x) || Double.isInfinite(x) || x < 1) {
      throw new IllegalArgumentException("startPosX must be a finite "
          + "number greater than or equal to 1");
    }

    startPosX = x;
  }

  /**
   * Returns the underlying JavaFX area chart.
   *
   * @return the area chart used by this view
   */
  public AreaChart<Number, Number> getChart() {
    return chart;
  }

  private AreaChart<Number, Number> createChart() {
    this.axisX = new NumberAxis(1, 2, 1);

    this.axisY = new NumberAxis();
    axisY.setSide(Side.RIGHT);

    axisY.setTickLabelFormatter(new StringConverter<Number>() {
      @Override
      public String toString(Number value) {
        return "$" + String.format("%.0f", value.doubleValue());
      }

      @Override
      public Number fromString(String string) {
        return Double.parseDouble(string.replace("%", ""));
      }
    });

    this.chart = new AreaChart<>(axisX, axisY);
    chart.setAnimated(false);
    axisX.setAnimated(false);
    axisY.setAnimated(false);
    chart.setCreateSymbols(false);
    chart.setLegendVisible(false);

    chart.getData().add(series);

    updateChartBasedOnMode();

    return chart;
  }

  /**
   * Adds a data point to the chart and updates the visible x-axis range.
   *
   * @param x the x-axis value
   * @param y the y-axis value
   * @throws NullPointerException if x or y is null
   */
  public void addData(Number x, Number y) {
    Objects.requireNonNull(x, "x cannot be null");
    Objects.requireNonNull(y, "y cannot be null");

    XYChart.Data<Number, Number> data = new XYChart.Data<>(x, y);

    this.series.getData().add(data);

    double valueX = x.doubleValue();
    axisX.setUpperBound(valueX);

    updateChartBasedOnMode();
  }

  /**
   * Removes all data points from the chart.
   */
  public void clearData() {
    this.series.getData().clear();
  }

  /**
   * Updates the y-axis bounds using the given highest and lowest prices.
   *
   * <p>The method adds padding around the values and prevents the axis from using
   * negative lower bounds.</p>
   *
   * @param highestPrice the highest value that should be visible
   * @param lowestPrice the lowest value that should be visible
   * @throws NullPointerException if highestPrice or lowestPrice is null
   */
  public void updateAxisY(BigDecimal highestPrice, BigDecimal lowestPrice) {
    Objects.requireNonNull(highestPrice, "highestPrice cannot be null");
    Objects.requireNonNull(lowestPrice, "lowestPrice cannot be null");

    axisY.setAutoRanging(false);

    double high = highestPrice.doubleValue();
    double low = lowestPrice.doubleValue();

    high = Math.max(0, high);
    low = Math.max(0, low);

    double range = high - low;

    if (range == 0) {
      double padding = Math.abs(high) * 0.05;

      if (padding == 0) {
        padding = 0.01;
      }

      low = Math.max(0, high - padding);
      high = high + padding;
      range = high - low;
    }

    double padding = range * 0.05;

    double rawLowerBound = low - padding;
    double rawUpperBound = high + padding;

    double tickUnit = calculateRoundTickUnit(rawUpperBound - rawLowerBound);

    double lowerBound = Math.floor(rawLowerBound / tickUnit) * tickUnit;
    double upperBound = Math.ceil(rawUpperBound / tickUnit) * tickUnit;

    // Prevent negative y-axis
    lowerBound = Math.max(0, lowerBound);

    // Safety: avoid lower == upper
    if (upperBound <= lowerBound) {
      upperBound = lowerBound + tickUnit;
    }

    axisY.setLowerBound(lowerBound);
    axisY.setUpperBound(upperBound);
    axisY.setTickUnit(tickUnit);
  }

  private double calculateRoundTickUnit(double range) {
    if (range <= 0 || Double.isNaN(range) || Double.isInfinite(range)) {
      return 1;
    }

    double roughTickUnit = range / 5;

    double exponent = Math.floor(Math.log10(roughTickUnit));
    double base = Math.pow(10, exponent);
    double fraction = roughTickUnit / base;

    double niceFraction;

    if (fraction <= 1) {
      niceFraction = 1;
    } else if (fraction <= 2) {
      niceFraction = 2;
    } else if (fraction <= 5) {
      niceFraction = 5;
    } else {
      niceFraction = 10;
    }

    return niceFraction * base;
  }

  /**
   * Updates the x-axis range and tick unit according to the selected chart mode.
   */
  public void updateChartBasedOnMode() {
    switch (chartMode) {
      case ONE_MONTH -> {
        if (this.axisX.getUpperBound() > TimeConstants.ONE_MONTH_IN_WEEKS) {
          axisX.setLowerBound(axisX.getUpperBound() - TimeConstants.ONE_MONTH_IN_WEEKS);
        }
        axisX.setTickUnit(1);
      }
      case THREE_MONTHS -> {
        if (this.axisX.getUpperBound() > TimeConstants.THREE_MONTHS_IN_WEEKS) {
          axisX.setLowerBound(axisX.getUpperBound() - TimeConstants.THREE_MONTHS_IN_WEEKS);
        }
        axisX.setTickUnit(1);
      }
      case SIX_MONTHS -> {
        if (this.axisX.getUpperBound() > TimeConstants.SIX_MONTHS_IN_WEEKS) {
          axisX.setLowerBound(axisX.getUpperBound() - TimeConstants.SIX_MONTHS_IN_WEEKS);
        }
        axisX.setTickUnit(Math.round((double) TimeConstants.SIX_MONTHS_IN_WEEKS / 10));
      }
      case ONE_YEAR -> {
        if (this.axisX.getUpperBound() > TimeConstants.ONE_YEAR_IN_WEEKS) {
          axisX.setLowerBound(axisX.getUpperBound() - TimeConstants.ONE_YEAR_IN_WEEKS);
        }
        axisX.setTickUnit(Math.round((double) TimeConstants.ONE_YEAR_IN_WEEKS / 10));
      }
      case MAX -> {
        axisX.setLowerBound(startPosX);
        if (axisX.getUpperBound() >= TimeConstants.THREE_MONTHS_IN_WEEKS) {
          axisX.setTickUnit(Math.round(axisX.getUpperBound() / 10));
        }
      }
      default -> logger.info("Invalid chart mode");
    }
  }

  private HBox filters() {
    Button oneMonthBtn = createFilterButton("1M", ChartMode.ONE_MONTH);
    Button threeMonthsBtn = createFilterButton("3M", ChartMode.THREE_MONTHS);
    Button sixMonthsBtn = createFilterButton("6M", ChartMode.SIX_MONTHS);
    Button oneYearBtn = createFilterButton("1Y", ChartMode.ONE_YEAR);
    Button maxBtn = createFilterButton("MAX", ChartMode.MAX);

    this.filterButtons = List.of(oneMonthBtn, threeMonthsBtn, sixMonthsBtn, oneYearBtn, maxBtn);

    filterButtons.forEach(b -> b.setId("filter-btn"));
    maxBtn.setId("filter-btn-clicked");

    HBox filters = new HBox();
    filters.setSpacing(4);
    filters.getStyleClass().add("filters");
    filters.getChildren().addAll(filterButtons);

    return filters;
  }

  private void handleFilterButtonClick(ChartMode mode) {
    this.chartMode = mode;
    updateChartBasedOnMode();
    logger.info("Switched chart mode to: " + this.chartMode);
  }

  private Button createFilterButton(String name, ChartMode mode) {
    Button filterBtn = new Button(name);

    filterBtn.setOnAction(e -> {
      handleFilterButtonClick(mode);

      filterButtons.forEach(b -> b.setId("filter-btn"));
      filterBtn.setId("filter-btn-clicked");
    });

    return filterBtn;
  }
}
