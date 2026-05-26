# IDATT2003 Millions

Millions is a JavaFX stock trading simulator. The player starts with a chosen amount of money, buys and sells shares, advances the market week by week, and tracks portfolio value over time.

## Features

- Start a new game with predefined or custom CSV stock data
- Buy and sell shares through a JavaFX interface
- Simulated weekly stock price changes
- Portfolio, transaction archive, and market overview pages
- Save and load game state
- Unit tests for the core model, transactions, calculators, and CSV handling

## Requirements

- JDK 25
- Maven

## Run

```bash
mvn javafx:run
```

## Test

```bash
mvn test
```

## Javadoc

Generate API documentation with:

```bash
mvn javadoc:javadoc
```

The generated files are placed in `target/reports/apidocs/`.

Open the generated Javadoc:

Windows:

```bash
start target\reports\apidocs\index.html
```

macOS:

```bash
open target/reports/apidocs/index.html
```

## Project Structure

```text
src/main/java/.../controller   Application and navigation controllers
src/main/java/.../model        Domain model: player, portfolio, exchange, stocks, transactions
src/main/java/.../view         JavaFX views, tables, charts, and popups
src/main/java/.../utils/io     CSV and save-file handling
src/main/resources             CSS, images, and stock CSV files
src/test/java                  JUnit tests
```

## Notes

Predefined stock data is loaded from `src/main/resources/sp500.csv` and `src/main/resources/nasdaq.csv`. Save files are stored under `saves/`, with related stock history data under `data/`.
