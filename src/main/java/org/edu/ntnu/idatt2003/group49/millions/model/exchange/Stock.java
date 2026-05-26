package org.edu.ntnu.idatt2003.group49.millions.model.exchange;

import org.edu.ntnu.idatt2003.group49.millions.model.calculator.ChangeCalculator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a stock.
 * A stock has a unique symbol, company name, sector and price history.
 * The most recent price in history is the current sales price.
 * If no sector is provided, the stock uses "-" as its sector.
 */
public class Stock {
  private final String symbol;
  private final String company;
  private List<BigDecimal> prices;
  private final String sector;

  /**
   * Constructs a Stock object with a specified symbol, company name,
   * and initial sales price. The sector is set to "-".
   *
   * @param symbol the unique symbol representing the stock (cannot be null or blank)
   * @param company the company name (cannot be null or blank)
   * @param salesPrice the initial sales price, which must be greater than zero
   * @throws NullPointerException if symbol, company or salesPrice is null
   * @throws IllegalArgumentException if {@code symbol} or {@code company} is blank,
   *                                  or if {@code salesPrice} is not positive
   */

  public Stock(String symbol, String company, BigDecimal salesPrice) {
    this(symbol, company, salesPrice, "-");
  }

  /**
   * Constructs a Stock object with a specified symbol, company name,
   * initial sales price and sector.
   *
   * @param symbol the unique symbol representing the stock (cannot be null or blank)
   * @param company the company name (cannot be null or blank)
   * @param salesPrice the initial sales price, which must be greater than zero
   * @param sector the stock sector; set to "-" if null or blank
   * @throws NullPointerException if symbol, company or salesPrice is null
   * @throws IllegalArgumentException if {@code symbol} or {@code company} is blank,
   *                                  or if {@code salesPrice} is not positive
   */
  public Stock(String symbol, String company, BigDecimal salesPrice, String sector) {
    this.symbol = Objects.requireNonNull(symbol, "symbol cannot be null");
    this.company = Objects.requireNonNull(company, "company cannot be null");
    this.prices = new ArrayList<>();

    Objects.requireNonNull(salesPrice, "salesPrice cannot be null");
    if (salesPrice.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("salesPrice must be greater than zero");
    }
    this.prices.add(salesPrice);
    if (symbol.isBlank()) {
      throw new IllegalArgumentException("Symbol cannot be blank");
    }
    if (company.isBlank()) {
      throw new IllegalArgumentException("Company cannot be blank");
    }

    if (sector == null || sector.isBlank()) {
      this.sector = "-";
    } else {
      this.sector = sector.trim();
    }
  }

  /**
   * Returns a string representation of the stock.
   *
   * @return a string containing the symbol, company name and current sales price
   */
  @Override
  public String toString() {
    return "Stock [symbol=" + symbol
        + ", company=" + company
        + ", prices=" + getSalesPrice()
        + ", change=" + getCurrentChange() + "]";
  }

  /**
   * Returns the Stock symbol.
   *
   * @return the stock symbol
   */
  public String getSymbol() {
    return symbol;
  }

  /**
   * Returns the company name.
   *
   * @return the name of the company
   */
  public String getCompany() {
    return company;
  }

  /**
   * Returns the stock sector.
   *
   * @return the stock sector, or {@code "-"} if no sector is registered
   */
  public String getSector() {
    return sector;
  }

  /**
   * Replaces the price history for this stock.
   *
   * <p>This method is primarily used when restoring saved stock history.
   *
   * @param prices the complete price history to set
   * @throws NullPointerException if {@code prices} or any price is {@code null}
   * @throws IllegalArgumentException if {@code prices} is empty or contains a non-positive price
   */
  public void setPrices(List<BigDecimal> prices) {
    Objects.requireNonNull(prices, "prices cannot be null");
    if (prices.isEmpty()) {
      throw new IllegalArgumentException("prices cannot be empty");
    }

    List<BigDecimal> validatedPrices = new ArrayList<>();
    for (BigDecimal price : prices) {
      Objects.requireNonNull(price, "prices cannot contain null");
      if (price.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("prices cannot contain non-positive values");
      }
      validatedPrices.add(price);
    }

    this.prices = validatedPrices;
  }

  /**
   * Returns the most recent sales price of the stock.
   *
   * @return the current sales price of the stock
   */
  public BigDecimal getSalesPrice() {
    return prices.getLast();
  }

  /**
   * Adds a new sales price to the price history.
   *
   * @param price the new sales price, which must be greater than zero
   * @throws NullPointerException if {@code price} is {@code null}
   * @throws IllegalArgumentException if {@code price} is not positive
   */
  public void addNewSalesPrice(BigDecimal price) {
    Objects.requireNonNull(price, "price cannot be null");
    if (price.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("price must be greater than zero");
    }
    prices.add(price);
  }

  /**
   * Returns all earlier prices for the stock
   *
   * @return an immutable list of historical prices
   */
  public List<BigDecimal> getHistoricalPrices() {
    return List.copyOf(prices);
  }

  /**
   * Returns the highest price for this stock.
   *
   * @return the highest price
   */
  public BigDecimal getHighestPrice() {
    return prices.stream().max(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
  }

  /**
   * Returns the lowest price for this stock.
   *
   * @return the lowest price
   */
  public BigDecimal getLowestPrice() {
    return prices.stream().min(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
  }

  /**
   * Returns the price change since last price update.
   *
   * @return pricechange the latest price change
   */
  public BigDecimal getLatestPriceChange() {

    if (prices.size() < 2) {
      return BigDecimal.ZERO;
    }

    BigDecimal latestPrice = getSalesPrice();
    BigDecimal previousPrice = prices.get(prices.size() - 2);

    return latestPrice.subtract(previousPrice);
  }

  /**
   * Calculates the percentage price change over the given week range.
   *
   * <p>If the price history is shorter than the requested range, the calculation
   * uses the first available price as the starting point.
   *
   * @param weekRange the number of weeks to look back
   * @return the percentage price change over the requested range
   * @throws IllegalArgumentException if {@code weekRange} is negative
   */
  public BigDecimal getChangeInWeekRange(int weekRange) {
    if (weekRange < 0) {
      throw new IllegalArgumentException("weekRange cannot be less than 0");
    }

    BigDecimal currentPrice = prices.getLast();

    if (prices.size() > weekRange) {
      BigDecimal startPrice = prices.get(prices.size() - weekRange);
      return ChangeCalculator.calculatePercentageChange(startPrice, currentPrice);
    }

    BigDecimal startPrice = prices.getFirst();

    return ChangeCalculator.calculatePercentageChange(startPrice, currentPrice);
  }

  /**
   * Calculates the percentage price change from the first registered price to the current price.
   *
   * @return the current percentage change since the first registered price
   */
  public BigDecimal getCurrentChange() {

    return ChangeCalculator.calculatePercentageChange(
      prices.getFirst(),
      prices.getLast()
    );
  }
}
