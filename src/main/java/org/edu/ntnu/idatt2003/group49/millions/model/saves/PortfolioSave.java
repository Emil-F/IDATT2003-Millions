package org.edu.ntnu.idatt2003.group49.millions.model.saves;

import org.edu.ntnu.idatt2003.group49.millions.model.exchange.Share;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record PortfolioSave(List<Share> shares, Map<Integer, BigDecimal> valueMap) {}
