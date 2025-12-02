package com.mdcorporation.Mark1.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

@Service
public class IndicatorService {

    /**
     * Calculate Exponential Moving Average (EMA)
     * @param prices List of price values
     * @param period The period for EMA calculation
     * @return List of EMA values
     */
    public List<Double> getEma(List<Double> prices, int period) {
        try {
            if (prices == null || prices.size() < period) {
                throw new IllegalArgumentException("Not enough prices provided. Required: " + period + ", Got: " + (prices != null ? prices.size() : 0));
            }

            List<Double> emas = new ArrayList<>();
            double multiplier = 2.0 / (period + 1);

            // 1. FILL PADDING: Add 0.0 for the indices before the period completes
            // This ensures emas.get(i) matches prices.get(i)
            for (int i = 0; i < period - 1; i++) {
                emas.add(0.0);
            }

            // 2. CALCULATE SEED: Simple Moving Average (SMA) for the first complete period
            double sum = 0;
            for (int i = 0; i < period; i++) {
                sum += prices.get(i);
            }
            double sma = sum / period;
            emas.add(sma);

            // 3. CALCULATE EMA: For the rest of the data
            for (int i = period; i < prices.size(); i++) {
                double prevEma = emas.get(i - 1);
                double currentPrice = prices.get(i);
                
                double ema = (currentPrice - prevEma) * multiplier + prevEma;
                emas.add(ema);
            }

            return emas;
        } catch (Exception e) {
            System.err.println("Error calculating EMA: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate mid prices from open and close prices
     * @param opens List of opening prices
     * @param closes List of closing prices
     * @return List of mid prices
     */
    public List<Double> getMidPrices(List<Double> opens, List<Double> closes) {
        try {
            if (opens == null || closes == null || opens.size() != closes.size()) {
                throw new IllegalArgumentException("Open and close price lists must have the same size. Opens: " + (opens != null ? opens.size() : 0) + ", Closes: " + (closes != null ? closes.size() : 0));
            }
            
            List<Double> midPrices = new ArrayList<>();
            for (int i = 0; i < opens.size(); i++) {
                double mid = (opens.get(i) + closes.get(i)) / 2.0;
                // Round to 3 decimal places
                mid = Math.round(mid * 1000.0) / 1000.0;
                midPrices.add(mid);
            }
            return midPrices;
        } catch (Exception e) {
            System.err.println("Error calculating mid prices: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate MACD (Moving Average Convergence Divergence)
     * @param prices List of price values
     * @return List of MACD values
     */
    public List<Double> getMacd(List<Double> prices) {
        try {
            // These are now both the same length as 'prices'
            List<Double> ema12 = getEma(prices, 12); 
            List<Double> ema26 = getEma(prices, 26);

            List<Double> macd = new ArrayList<>();

            for (int i = 0; i < prices.size(); i++) {
                // We can only calculate MACD once the "slow" EMA (26) is valid
                // Before index 25 (the 26th item), EMA26 is 0.0, so MACD is invalid.
                if (ema26.get(i) == 0.0) {
                    macd.add(0.0);
                } else {
                    double diff = ema12.get(i) - ema26.get(i);
                    macd.add(diff);
                }
            }

            return macd;
        } catch (Exception e) {
            System.err.println("Error calculating MACD: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate RSI (Relative Strength Index) for scalping (short periods)
     */
    public List<Double> getRsi(List<Double> prices, int period) {
        try {
            if (prices == null || prices.size() <= period) {
                throw new IllegalArgumentException("Not enough prices for RSI calculation. Required: " + period + ", Got: " + (prices != null ? prices.size() : 0));
            }

            List<Double> gains = new ArrayList<>();
            List<Double> losses = new ArrayList<>();
            
            // Calculate gains and losses
            for (int i = 1; i < prices.size(); i++) {
                double change = prices.get(i) - prices.get(i - 1);
                gains.add(change > 0 ? change : 0.0);
                losses.add(change < 0 ? Math.abs(change) : 0.0);
            }

            List<Double> rsiValues = new ArrayList<>();
            double avgGain = gains.subList(0, period).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double avgLoss = losses.subList(0, period).stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

            // First RSI value
            double rs = avgLoss == 0 ? 100 : avgGain / avgLoss;
            rsiValues.add(100 - (100 / (1 + rs)));

            // Subsequent RSI values
            for (int i = period; i < gains.size(); i++) {
                avgGain = ((avgGain * (period - 1)) + gains.get(i)) / period;
                avgLoss = ((avgLoss * (period - 1)) + losses.get(i)) / period;
                
                rs = avgLoss == 0 ? 100 : avgGain / avgLoss;
                rsiValues.add(100 - (100 / (1 + rs)));
            }

            return rsiValues;
        } catch (Exception e) {
            System.err.println("Error calculating RSI: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate Bollinger Bands for volatility measurement
     */
    public BollingerBands getBollingerBands(List<Double> prices, int period, double stdDevMultiplier) {
        try {
            List<Double> middleBand = getEma(prices, period); // Or SMA
            List<Double> upperBand = new ArrayList<>();
            List<Double> lowerBand = new ArrayList<>();
            
            for (int i = period - 1; i < prices.size(); i++) {
                double mean = middleBand.get(i - period + 1);
                double sumSquaredDiff = 0;
                
                for (int j = i - period + 1; j <= i; j++) {
                    sumSquaredDiff += Math.pow(prices.get(j) - mean, 2);
                }
                
                double stdDev = Math.sqrt(sumSquaredDiff / period);
                upperBand.add(mean + (stdDev * stdDevMultiplier));
                lowerBand.add(mean - (stdDev * stdDevMultiplier));
            }
            
            return new BollingerBands(upperBand, middleBand, lowerBand);
        } catch (Exception e) {
            System.err.println("Error calculating Bollinger Bands: " + e.getMessage());
            e.printStackTrace();
            // Return empty bands instead of throwing exception
            return new BollingerBands(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
    }

    /**
     * Calculate Average True Range (ATR) for volatility
     */
    public List<Double> getAtr(List<Double> highs, List<Double> lows, List<Double> closes, int period) {
        try {
            if (highs == null || lows == null || closes == null || highs.size() != lows.size() || highs.size() != closes.size()) {
                throw new IllegalArgumentException("High, low, and close lists must have same size. Highs: " + (highs != null ? highs.size() : 0) + ", Lows: " + (lows != null ? lows.size() : 0) + ", Closes: " + (closes != null ? closes.size() : 0));
            }

            List<Double> trueRanges = new ArrayList<>();
            for (int i = 1; i < highs.size(); i++) {
                double tr1 = highs.get(i) - lows.get(i);
                double tr2 = Math.abs(highs.get(i) - closes.get(i - 1));
                double tr3 = Math.abs(lows.get(i) - closes.get(i - 1));
                trueRanges.add(Math.max(tr1, Math.max(tr2, tr3)));
            }

            return getEma(trueRanges, period);
        } catch (Exception e) {
            System.err.println("Error calculating ATR: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate Volume-Weighted Average Price (VWAP)
     */
    public List<Double> getVwap(List<Double> highs, List<Double> lows, List<Double> closes, 
                           List<Double> volumes, int period) {
        try {
            List<Double> vwapValues = new ArrayList<>();
            
            for (int i = period - 1; i < highs.size(); i++) {
                double cumulativeTypicalVolume = 0;
                double cumulativeVolume = 0;
                
                for (int j = i - period + 1; j <= i; j++) {
                    double typicalPrice = (highs.get(j) + lows.get(j) + closes.get(j)) / 3.0;
                    cumulativeTypicalVolume += typicalPrice * volumes.get(j);
                    cumulativeVolume += volumes.get(j);
                }
                
                vwapValues.add(cumulativeTypicalVolume / cumulativeVolume);
            }
            
            return vwapValues;
        } catch (Exception e) {
            System.err.println("Error calculating VWAP: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate Rate of Change (ROC) for momentum
     */
    public List<Double> getRoc(List<Double> prices, int period) {
        try {
            List<Double> rocValues = new ArrayList<>();
            
            for (int i = period; i < prices.size(); i++) {
                double roc = ((prices.get(i) - prices.get(i - period)) / prices.get(i - period)) * 100;
                rocValues.add(roc);
            }
            
            return rocValues;
        } catch (Exception e) {
            System.err.println("Error calculating ROC: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    /**
     * Calculate price position relative to recent range (for mean reversion)
     */
    public List<Double> getPricePositionInRange(List<Double> highs, List<Double> lows, List<Double> closes, int period) {
        try {
            List<Double> positions = new ArrayList<>();
            
            for (int i = period - 1; i < closes.size(); i++) {
                double highestHigh = Collections.max(highs.subList(i - period + 1, i + 1));
                double lowestLow = Collections.min(lows.subList(i - period + 1, i + 1));
                double range = highestHigh - lowestLow;
                
                if (range == 0) {
                    positions.add(0.5); // Neutral position if no range
                } else {
                    double position = (closes.get(i) - lowestLow) / range;
                    positions.add(position);
                }
            }
            
            return positions;
        } catch (Exception e) {
            System.err.println("Error calculating price position in range: " + e.getMessage());
            e.printStackTrace();
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }
    }

    // Helper class for Bollinger Bands
    public static class BollingerBands {
        public final List<Double> upperBand;
        public final List<Double> middleBand;
        public final List<Double> lowerBand;
        
        public BollingerBands(List<Double> upperBand, List<Double> middleBand, List<Double> lowerBand) {
            this.upperBand = upperBand;
            this.middleBand = middleBand;
            this.lowerBand = lowerBand;
        }
    }

    /**
     * Demonstrate the indicators with sample data
     */
    public void demonstrateIndicators() {
        try {
            // Sample price data
            List<Double> samplePrices = List.of(
                100.0, 101.2, 102.5, 103.1, 104.0, 105.2, 106.0, 107.3, 108.1, 109.0,
                110.2, 111.0, 112.3, 113.1, 114.0, 115.2, 116.0, 117.3, 118.1, 119.0,
                120.2, 121.0, 122.3, 123.1, 124.0, 125.2, 126.0, 127.3, 128.1, 129.0,
                130.2, 131.0, 132.3, 133.1, 134.0, 135.2, 136.0, 137.3, 138.1, 139.0,
                140.2, 141.0, 142.3, 143.1, 144.0, 145.2, 146.0, 147.3, 148.1, 149.0
            );

            System.out.println("=== INDICATOR DEMONSTRATION ===");
            System.out.println("Sample Prices: " + samplePrices.subList(0, 10) + "...");

            // Calculate EMA
            List<Double> ema12 = getEma(samplePrices, 12);
            List<Double> ema26 = getEma(samplePrices, 26);
            
            System.out.println("EMA 12 (last 5 values): " + ema12.subList(Math.max(0, ema12.size() - 5), ema12.size()));
            System.out.println("EMA 26 (last 5 values): " + ema26.subList(Math.max(0, ema26.size() - 5), ema26.size()));

            // Calculate MACD
            List<Double> macd = getMacd(samplePrices);
            System.out.println("MACD (last 5 values): " + macd.subList(Math.max(0, macd.size() - 5), macd.size()));

            // Sample mid prices calculation
            List<Double> sampleOpens = List.of(100.0, 101.0, 102.0, 103.0, 104.0);
            List<Double> sampleCloses = List.of(100.5, 101.5, 102.5, 103.5, 104.5);
            List<Double> midPrices = getMidPrices(sampleOpens, sampleCloses);
            System.out.println("Mid Prices: " + midPrices);
            System.out.println("=== END INDICATOR DEMONSTRATION ===");
        } catch (Exception e) {
            System.err.println("Error in demonstrateIndicators: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Enhanced demonstration with new indicators
     */
    public void demonstrateEnhancedIndicators() {
        try {
            // Sample data
            List<Double> samplePrices = List.of(100.0, 101.2, 102.5, 103.1, 104.0, 105.2, 106.0, 107.3, 108.1, 109.0);
            List<Double> sampleHighs = List.of(101.0, 102.0, 103.0, 104.0, 105.0, 106.0, 107.0, 108.0, 109.0, 110.0);
            List<Double> sampleLows = List.of(99.0, 100.0, 101.0, 102.0, 103.0, 104.0, 105.0, 106.0, 107.0, 108.0);
            List<Double> sampleVolumes = List.of(1000.0, 1200.0, 800.0, 1500.0, 900.0, 1100.0, 1300.0, 700.0, 1600.0, 1000.0);

            System.out.println("=== ENHANCED INDICATOR DEMONSTRATION ===");
            
            // RSI for scalping (short period)
            List<Double> rsi = getRsi(samplePrices, 5);
            System.out.println("RSI 5 (last 3): " + rsi.subList(Math.max(0, rsi.size() - 3), rsi.size()));

            // Bollinger Bands
            BollingerBands bb = getBollingerBands(samplePrices, 5, 2.0);
            System.out.println("BB Upper (last 3): " + bb.upperBand.subList(Math.max(0, bb.upperBand.size() - 3), bb.upperBand.size()));

            // Rate of Change
            List<Double> roc = getRoc(samplePrices, 3);
            System.out.println("ROC 3 (last 3): " + roc.subList(Math.max(0, roc.size() - 3), roc.size()));

            System.out.println("=== END ENHANCED DEMONSTRATION ===");
        } catch (Exception e) {
            System.err.println("Error in demonstrateEnhancedIndicators: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Resample 1-minute data to 15-minute data
     * @param candles1min List of 1-minute candles [Open, High, Low, Close, Volume]
     * @return List of 15-minute candles [Open, High, Low, Close, Volume]
     */
    public List<List<Double>> resampleTo15Min(List<List<Double>> candles1min) {
        try {
            if (candles1min == null || candles1min.isEmpty()) {
                return new ArrayList<>();
            }
            
            List<List<Double>> candles15min = new ArrayList<>();
            
            // Process in groups of 15 (15 minutes = 15 x 1-minute candles)
            for (int i = 0; i < candles1min.size(); i += 15) {
                int endIndex = Math.min(i + 15, candles1min.size());
                List<List<Double>> group = candles1min.subList(i, endIndex);
                
                if (group.isEmpty()) continue;
                
                // Calculate 15-minute candle from 1-minute candles
                double open = group.get(0).get(0); // Open of first 1-min candle
                double high = group.stream().mapToDouble(c -> c.get(1)).max().orElse(0.0);
                double low = group.stream().mapToDouble(c -> c.get(2)).min().orElse(0.0);
                double close = group.get(group.size() - 1).get(3); // Close of last 1-min candle
                double volume = group.stream().mapToDouble(c -> c.get(4)).sum();
                
                List<Double> fifteenMinCandle = List.of(open, high, low, close, volume);
                candles15min.add(fifteenMinCandle);
            }
            
            return candles15min;
        } catch (Exception e) {
            System.err.println("Error resampling to 15-minute data: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}