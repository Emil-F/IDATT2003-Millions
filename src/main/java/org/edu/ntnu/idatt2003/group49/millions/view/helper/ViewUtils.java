package org.edu.ntnu.idatt2003.group49.millions.view.helper;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class ViewUtils {
  public static String formatNumber(BigDecimal number) {
    DecimalFormatSymbols symbols = new DecimalFormatSymbols();
    symbols.setGroupingSeparator(' ');
    symbols.setDecimalSeparator('.');

    DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);
    return formatter.format(number);
  }
}
