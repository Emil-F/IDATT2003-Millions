package org.edu.ntnu.idatt2003.group49.millions.view.helper;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Objects;

/**
 * Utility methods used by the view layer.
 */
public final class ViewUtils {
  private ViewUtils() {
  }

  /**
   * Formats a decimal number for display with two decimal places and spaces as grouping separators.
   *
   * @param number the number to format
   * @return the formatted number
   * @throws NullPointerException if number is null
   */
  public static String formatNumber(BigDecimal number) {
    Objects.requireNonNull(number, "number cannot be null");

    DecimalFormatSymbols symbols = new DecimalFormatSymbols();
    symbols.setGroupingSeparator(' ');
    symbols.setDecimalSeparator('.');

    DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);
    return formatter.format(number);
  }
}