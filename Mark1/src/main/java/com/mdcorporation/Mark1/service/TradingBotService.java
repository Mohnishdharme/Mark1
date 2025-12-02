package com.mdcorporation.Mark1.service;

import com.mdcorporation.Mark1.entity.TradeHistory;
import com.mdcorporation.Mark1.repository.TradeHistoryRepository;
import com.mdcorporation.Mark1.service.IndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

@Service
public class TradingBotService {
    
    @Autowired
    private BinanceWebSocketService binanceService;
    
    @Autowired
    private WalletService walletService;
    
    @Autowired
    private IndicatorService indicatorService;
    
    @Autowired
    private CandleDataService candleDataService;
    
    @Autowired
    private TradeHistoryRepository tradeHistoryRepository;
    
    @Autowired
    private TransactionTemplate transactionTemplate;
    
    // --- Configuration - High-Frequency Scalping ---
    private static final int MOMENTUM_SHORT_AVG_PERIOD = 5;    // Shorter average for momentum
    private static final int MOMENTUM_LONG_AVG_PERIOD = 20;    // Longer average for momentum
    private static final double MOMENTUM_THRESHOLD = 0.00005;  // 0.005% sensitivity for entries
    private static final double PROFIT_TARGET_PERCENT = 0.0008; // 0.08% profit target
    private static final double STOP_LOSS_PERCENT = 0.0004;    // 0.04% initial stop loss
    private static final double TRAILING_STOP_PERCENT = 0.0002; // 0.02% trailing stop
    private static final int POSITION_TIME_LIMIT_MS = 60 * 1000; // 60 seconds max per trade
    private static final int PRICE_HISTORY_MAX_SIZE = 100;
    private static final int BOT_QUANTITY = 1;

    // --- New Configuration ---
    private static final int VOLUME_AVG_PERIOD = 20;   // Compare current vol against last 20 ticks/minutes
    private static final double VOLUME_SPIKE_THRESHOLD = 1.5; // Current vol must be 1.5x the average
    
    // Default user ID for demo purposes
    private static final Long DEFAULT_USER_ID = 1L;
    
    // --- Global State Variables ---
    private volatile String botStatus = "STOPPED"; // 'STOPPED', 'RUNNING', 'POSITION_OPEN'
    private volatile double currentPrice = 0.0;
    private final List<Double> priceHistory = new ArrayList<>();

    // --- New State Variables ---
    private final List<Double> volumeHistory = new ArrayList<>();
    
    private volatile Position position = null;
    
    private volatile double totalPnl = 0.0;
    private volatile int numTrades = 0;
    private volatile int numWins = 0;
    private final List<TradeRecord> tradeLog = new ArrayList<>(); // Trade history
    
    private Timer positionTimer = null;
    
    // Track last time we tried to open a position to prevent spam
    private volatile long lastPositionAttemptTime = 0;
    private static final long POSITION_ATTEMPT_DELAY_MS = 2000; // 2 seconds delay between attempts
    
    // Track current position P&L in real-time
    private volatile double currentPositionPnl = 0.0;
    
    // Trade type filter ('LONG', 'SHORT', or 'BOTH')
    private volatile String tradeTypeFilter = "BOTH";
    
    // Cryptocurrency symbols and their base prices
    private final Map<String, Double> cryptoPrices = new HashMap<>();
    
    // Fallback prices for when WebSocket is not available
    private final Map<String, Double> fallbackPrices = new HashMap<>();
    
    // Indicator data
    private volatile List<Double> ema12 = new ArrayList<>();
    private volatile List<Double> ema26 = new ArrayList<>();
    private volatile List<Double> macd = new ArrayList<>();
    private volatile List<Double> midPrices = new ArrayList<>();
    private volatile List<Double> rsi = new ArrayList<>();
    private volatile IndicatorService.BollingerBands bollingerBands = new IndicatorService.BollingerBands(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    private volatile List<Double> atr = new ArrayList<>();
    private volatile List<Double> vwap = new ArrayList<>();
    private volatile List<Double> roc = new ArrayList<>();
    private volatile List<Double> pricePositionInRange = new ArrayList<>();
    
    public TradingBotService() {
        // Initialize with some base prices for demonstration
        fallbackPrices.put("BTC", 45000.0);
        fallbackPrices.put("ETH", 3000.0);
        fallbackPrices.put("BNB", 400.0);
        fallbackPrices.put("ADA", 1.2);
        fallbackPrices.put("SOL", 100.0);
        
        // Copy to cryptoPrices as initial values
        cryptoPrices.putAll(fallbackPrices);
    }
    
    @EventListener(ContextRefreshedEvent.class)
    public void init() {
        // Add listener for price updates after beans are fully initialized
        binanceService.addPriceVolumeUpdateListener(new BinanceWebSocketService.PriceVolumeUpdateListener() {
            @Override
            public void onPriceVolumeUpdate(String symbol, double price, double volume) {
                handlePriceUpdate(symbol, price, volume);
            }
        });
        
        // Don't automatically start the bot - let the frontend control this
        System.out.println("TradingBotService initialized. Waiting for frontend to start bot.");
    }
    
    // --- Inner Classes ---
    public static class Position {
        public String type; // 'LONG'/'SHORT'
        public double entryPrice;
        public long entryTime;
        public int quantity;
        public double initialStopLoss;
        public double trailingStopValue;
        
        public Position(String type, double entryPrice, long entryTime, int quantity) {
            this.type = type;
            this.entryPrice = entryPrice;
            this.entryTime = entryTime;
            this.quantity = quantity;
            this.initialStopLoss = type.equals("LONG") ? 
                entryPrice * (1 - STOP_LOSS_PERCENT) : 
                entryPrice * (1 + STOP_LOSS_PERCENT);
            this.trailingStopValue = type.equals("LONG") ? 
                entryPrice * (1 - TRAILING_STOP_PERCENT) : 
                entryPrice * (1 + TRAILING_STOP_PERCENT);
        }
    }
    
    public static class TradeRecord {
        public long timestamp;
        public String type;
        public double entryPrice;
        public double exitPrice;
        public double pnl;
        public String status;
        
        public TradeRecord(long timestamp, String type, double entryPrice, double exitPrice, double pnl, String status) {
            this.timestamp = timestamp;
            this.type = type;
            this.entryPrice = entryPrice;
            this.exitPrice = exitPrice;
            this.pnl = pnl;
            this.status = status;
        }
        
        public String getFormattedTime() {
            return LocalDateTime.ofEpochSecond(timestamp/1000, 0, java.time.ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        }
    }
    
    public static class BotState {
        public String status;
        public double currentPrice;
        public String positionInfo;
        public String positionType;
        public double totalPnl;
        public int numTrades;
        public int numWins;
        public double winRate;
        public List<TradeRecord> tradeLog;
        public boolean canStart;
        public boolean canStop;
        public boolean canClose;
        
        // Indicator data
        public List<Double> ema12;
        public List<Double> ema26;
        public List<Double> macd;
        public List<Double> midPrices;
        public List<Double> rsi;
        public IndicatorService.BollingerBands bollingerBands;
        public List<Double> atr;
        public List<Double> vwap;
        public List<Double> roc;
        public List<Double> pricePositionInRange;
        
        // Volume data
        public List<Double> volumeHistory;
        public Double currentVolumeRatio;
        
        public BotState(String status, double currentPrice, String positionInfo, String positionType,
                       double totalPnl, int numTrades, int numWins, double winRate,
                       List<TradeRecord> tradeLog, 
                       boolean canStart, boolean canStop, boolean canClose,
                       List<Double> ema12, List<Double> ema26, List<Double> macd, List<Double> midPrices,
                       List<Double> rsi, IndicatorService.BollingerBands bollingerBands, List<Double> atr,
                       List<Double> vwap, List<Double> roc, List<Double> pricePositionInRange,
                       List<Double> volumeHistory, Double currentVolumeRatio) {
            this.status = status;
            this.currentPrice = currentPrice;
            this.positionInfo = positionInfo;
            this.positionType = positionType;
            this.totalPnl = totalPnl;
            this.numTrades = numTrades;
            this.numWins = numWins;
            this.winRate = winRate;
            this.tradeLog = tradeLog;
            this.canStart = canStart;
            this.canStop = canStop;
            this.canClose = canClose;
            this.ema12 = ema12;
            this.ema26 = ema26;
            this.macd = macd;
            this.midPrices = midPrices;
            this.rsi = rsi;
            this.bollingerBands = bollingerBands;
            this.atr = atr;
            this.vwap = vwap;
            this.roc = roc;
            this.pricePositionInRange = pricePositionInRange;
            this.volumeHistory = volumeHistory;
            this.currentVolumeRatio = currentVolumeRatio;
        }
    }
    
    // --- Public Methods ---
    
    public synchronized void startBot() {
        if (!botStatus.equals("RUNNING")) {
            botStatus = "RUNNING";
            System.out.println("Bot started");
            
            // Demonstrate indicators when bot starts
            indicatorService.demonstrateIndicators();
            
            // Connect to Binance WebSocket for the current symbol
            binanceService.connectToSymbol(binanceService.getCurrentSymbol());
        }
    }
    
    public synchronized void stopBot() {
        if (!botStatus.equals("STOPPED")) {
            botStatus = "STOPPED";
            System.out.println("Bot stopped");
            
            // Close position if open
            if (position != null) {
                closePosition("Bot Stopped");
            }
        }
    }
    
    public synchronized void closePosition() {
        closePosition("Manual Close");
    }
    
    public synchronized BotState getBotState() {
        String status = botStatus;
        double currentPrice = this.currentPrice;
        String positionInfo = position == null ? "Position: None" : 
            "Position: " + position.type + " @ $" + String.format("%.2f", position.entryPrice) + 
            ", Quantity: " + position.quantity +
            ", Current P&L: $" + String.format("%.2f", currentPositionPnl);
        String positionType = position == null ? "None" : position.type;
        double totalPnl = this.totalPnl;
        int numTrades = this.numTrades;
        int numWins = this.numWins;
        double winRate = numTrades > 0 ? ((double) numWins / numTrades) * 100 : 0.0;
        List<TradeRecord> tradeLog = new ArrayList<>(this.tradeLog);
        boolean canStart = botStatus.equals("STOPPED");
        boolean canStop = botStatus.equals("RUNNING");
        boolean canClose = botStatus.equals("POSITION_OPEN");
        
        // Indicator data
        List<Double> ema12 = new ArrayList<>(this.ema12);
        List<Double> ema26 = new ArrayList<>(this.ema26);
        List<Double> macd = new ArrayList<>(this.macd);
        List<Double> midPrices = new ArrayList<>(this.midPrices);
        List<Double> rsi = new ArrayList<>(this.rsi);
        IndicatorService.BollingerBands bollingerBands = this.bollingerBands;
        List<Double> atr = new ArrayList<>(this.atr);
        List<Double> vwap = new ArrayList<>(this.vwap);
        List<Double> roc = new ArrayList<>(this.roc);
        List<Double> pricePositionInRange = new ArrayList<>(this.pricePositionInRange);
        
        // Volume data
        List<Double> volumeHistory = new ArrayList<>(this.volumeHistory);
        Double currentVolumeRatio = volumeHistory.size() > 0 ? 
            calculateVolumeRatio(volumeHistory.get(volumeHistory.size() - 1)) : null;
        
        return new BotState(status, currentPrice, positionInfo, positionType, totalPnl, numTrades, numWins, winRate, tradeLog, canStart, canStop, canClose, ema12, ema26, macd, midPrices, rsi, bollingerBands, atr, vwap, roc, pricePositionInRange, volumeHistory, currentVolumeRatio);
    }
    
    public synchronized void updatePrice(double price) {
        handlePriceUpdate(binanceService.getCurrentSymbol(), price);
    }
    
    public synchronized Double getCryptoPrice(String symbol) {
        return binanceService.getCurrentPrice(symbol);
    }
    
    public synchronized void setCryptoSymbol(String symbol) {
        System.out.println("Setting crypto symbol to: " + symbol);
        binanceService.setCurrentSymbol(symbol);
    }

    public synchronized String getTradeTypeFilter() {
        return tradeTypeFilter;
    }
    
    public synchronized void setTradeTypeFilter(String filter) {
        if ("LONG".equals(filter) || "SHORT".equals(filter) || "BOTH".equals(filter)) {
            this.tradeTypeFilter = filter;
        }
    }
    
    public synchronized String getWebSocketStatus() {
        String status = "Price WebSocket: " + (currentPrice > 0 ? "✅ Receiving data" : "❌ No data") + "\n";
        status += "Current Price: " + currentPrice + "\n";
        status += "Current Symbol: " + binanceService.getCurrentSymbol() + "\n";
        return status;
    }

    public synchronized String getCurrentSymbol() {
        return binanceService.getCurrentSymbol();
    }
    
    public BinanceWebSocketService getBinanceService() {
        return binanceService;
    }

    // --- Private Methods ---
    
    /**
     * Calculate actual monetary P&L based on position size and price movement
     * @param exitPrice The exit price of the position
     * @return The actual monetary P&L
     */
    private double calculateActualPnl(double exitPrice) {
        // Calculate actual monetary P&L based on position size and price movement
        double priceDifference = exitPrice - position.entryPrice;
        double directionalMultiplier = position.type.equals("LONG") ? 1 : -1;
        return priceDifference * directionalMultiplier * position.quantity;
    }
    
    /**
     * Create a TradeHistory entity with the provided details
     * @param exitPrice The exit price of the position
     * @param pnl The profit/loss of the trade
     * @param reason The reason for closing the position
     * @return A populated TradeHistory entity
     */
    private TradeHistory createTradeHistoryEntity(double exitPrice, double pnl, String reason) {
        TradeHistory tradeHistory = new TradeHistory();
        tradeHistory.setTimestamp(LocalDateTime.now());
        tradeHistory.setTradeType(position.type);
        tradeHistory.setEntryPrice(BigDecimal.valueOf(position.entryPrice));
        tradeHistory.setExitPrice(BigDecimal.valueOf(exitPrice));
        tradeHistory.setPnl(BigDecimal.valueOf(pnl));
        tradeHistory.setStatus(reason);
        tradeHistory.setUserId(DEFAULT_USER_ID);
        tradeHistory.setSymbol(binanceService.getCurrentSymbol().toUpperCase());
        tradeHistory.setQuantity(position.quantity);
        return tradeHistory;
    }
    
    /**
     * Clean up position-related resources and reset state
     */
    private void cleanupPosition() {
        if (positionTimer != null) {
            positionTimer.cancel();
            positionTimer = null;
        }
        position = null;
        if (botStatus.equals("POSITION_OPEN")) {
            botStatus = "RUNNING";
        }
        // Use TransactionTemplate for transaction management to ensure it works in WebSocket context
        transactionTemplate.executeWithoutResult(status -> {
            try {
                walletService.updatePositionValue(0.0);
            } catch (Exception e) {
                System.err.println("Failed to update position value: " + e.getMessage());
                // Transaction will roll back automatically
                throw new RuntimeException("Position value update failed", e);
            }
        });
        currentPositionPnl = 0.0;
    }
    
    /**
     * Closes the current position and saves trade to database
     * @param reason Reason for closing the position
     */
    private synchronized void closePosition(String reason) {
        if (position == null) {
            System.out.println("No position to close");
            return;
        }
        
        // Use TransactionTemplate for transaction management to ensure it works in WebSocket context
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            try {
                // Get the symbol for the trade
                String tradeSymbol = binanceService.getCurrentSymbol().toUpperCase();
                
                // Validate we can perform wallet operations first
                double exitPrice = currentPrice;
                double pnl = calculateActualPnl(exitPrice);
                double absolutePnl = Math.abs(pnl);
                
                // Check sufficient funds for losses
                if (pnl < 0) {
                    double availableBalance = walletService.getAvailableBalance();
                    if (availableBalance < absolutePnl) {
                        System.err.println("Insufficient funds to cover loss: " + absolutePnl + ". Available balance: " + availableBalance);
                        // Handle appropriately - don't close position if insufficient funds
                        return;
                    }
                }
                
                // Save trade to database
                TradeHistory tradeHistory = createTradeHistoryEntity(exitPrice, pnl, reason);
                TradeHistory savedTrade = tradeHistoryRepository.save(tradeHistory);
                System.out.println("Trade history saved to database: ID=" + savedTrade.getId() + ", Symbol=" + savedTrade.getSymbol() + ", P&L=$" + savedTrade.getPnl());
                
                // Update wallet
                if (pnl >= 0) {
                    walletService.deposit(pnl);
                } else {
                    walletService.withdraw(absolutePnl);
                }
                
                // Only clear position after successful operations
                logTrade(position.type, position.entryPrice, exitPrice, pnl, reason);
                cleanupPosition();
                
                System.out.println("Position closed successfully. P&L: $" + String.format("%.2f", pnl) + " (" + reason + ")");
                
            } catch (Exception e) {
                System.err.println("Failed to close position: " + e.getMessage());
                // Transaction will roll back automatically
                throw new RuntimeException("Position close failed", e);
            }
        });
    }
    
    private synchronized void handlePriceUpdate(String symbol, double price) {
        handlePriceUpdate(symbol, price, 0.0); // Fallback to 0 volume
    }

    // Update this method signature to accept volume
    private synchronized void handlePriceUpdate(String symbol, double price, double volume) { 
        if (!symbol.equals(binanceService.getCurrentSymbol())) {
            return;
        }
        
        currentPrice = price;
        cryptoPrices.put(symbol, price);
        
        // Update price history
        priceHistory.add(price);
        if (priceHistory.size() > PRICE_HISTORY_MAX_SIZE) {
            priceHistory.remove(0);
        }
        
        // --- NEW: Update Volume History ---
        // Note: In a real scenario, you want to accumulate volume per minute. 
        // For this scalper, we will track volume per tick/update.
        volumeHistory.add(volume);
        if (volumeHistory.size() > VOLUME_AVG_PERIOD + 10) {
            volumeHistory.remove(0); // Keep list size manageable
        }
        
        // Update position P&L in real-time
        if (position != null) {
            currentPositionPnl = (currentPrice - position.entryPrice) * 
                           (position.type.equals("LONG") ? 1 : -1) * position.quantity;
            // Use TransactionTemplate for transaction management to ensure it works in WebSocket context
            transactionTemplate.executeWithoutResult(status -> {
                try {
                    walletService.updatePositionValue(currentPositionPnl);
                } catch (Exception e) {
                    System.err.println("Failed to update position value: " + e.getMessage());
                    // Transaction will roll back automatically
                    throw new RuntimeException("Position value update failed", e);
                }
            });
        }
        
        // Calculate indicators if we have enough price data
        if (priceHistory.size() >= 26) { // Need at least 26 prices for EMA26
            try {
                ema12 = indicatorService.getEma(priceHistory, 12);
                ema26 = indicatorService.getEma(priceHistory, 26);
                macd = indicatorService.getMacd(priceHistory);
                rsi = indicatorService.getRsi(priceHistory, 14); // Standard RSI period
                roc = indicatorService.getRoc(priceHistory, 10); // ROC over 10 periods
                
                // Generate realistic high/low/close data from price history
                // For scalping, we'll treat each price as a tick and group them into bars
                List<Double> barHighs = new ArrayList<>();
                List<Double> barLows = new ArrayList<>();
                List<Double> barCloses = new ArrayList<>();
                List<Double> barVolumes = new ArrayList<>();
                
                // Create bars from price history (grouping recent prices)
                int barSize = Math.max(3, priceHistory.size() / 10); // Dynamic bar size
                for (int i = 0; i <= priceHistory.size() - barSize; i += barSize) {
                    List<Double> barPrices = priceHistory.subList(i, Math.min(i + barSize, priceHistory.size()));
                    barHighs.add(Collections.max(barPrices));
                    barLows.add(Collections.min(barPrices));
                    barCloses.add(barPrices.get(barPrices.size() - 1)); // Last price as close
                    barVolumes.add((double) barPrices.size() * 1000); // Simple volume calculation
                }
                
                if (barHighs.size() >= 5) {
                    bollingerBands = indicatorService.getBollingerBands(barCloses, 5, 2.0);
                    atr = indicatorService.getAtr(barHighs, barLows, barCloses, 5);
                    vwap = indicatorService.getVwap(barHighs, barLows, barCloses, barVolumes, 5);
                    pricePositionInRange = indicatorService.getPricePositionInRange(barHighs, barLows, barCloses, 5);
                }
                
                // For mid prices, we use adjacent prices to simulate open/close
                if (priceHistory.size() >= 6) {
                    List<Double> opens = new ArrayList<>();
                    List<Double> closes = new ArrayList<>();
                    // Take pairs of prices as open/close
                    for (int i = 0; i <= priceHistory.size() - 2 && opens.size() < 10; i += 2) {
                        opens.add(priceHistory.get(i));
                        closes.add(priceHistory.get(i + 1));
                    }
                    midPrices = indicatorService.getMidPrices(opens, closes);
                }
            } catch (Exception e) {
                System.err.println("Error calculating indicators: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Execute trading strategy on each price tick
        tradingStrategy(volume); 
    }
    
    private synchronized void openPosition(String type) {
        // Check if the trade type is allowed by the filter
        if (!"BOTH".equals(tradeTypeFilter) && !type.equals(tradeTypeFilter)) {
            System.out.println("Trade type " + type + " is filtered out. Current filter: " + tradeTypeFilter);
            return;
        }
        
        if (position != null) {
            return;
        }
        
        // Get the symbol for the trade
        String tradeSymbol = binanceService.getCurrentSymbol().toUpperCase();
        
        double entryPrice = currentPrice;
        double positionValue = entryPrice * BOT_QUANTITY;
        
        System.out.println("Opening " + type + " position for " + tradeSymbol + ". Entry: $" + String.format("%.2f", entryPrice) + 
                          ", Quantity: " + BOT_QUANTITY + ", Position Value: $" + String.format("%.2f", positionValue));
        
        // Deduct position value from wallet using TransactionTemplate for WebSocket context
        transactionTemplate.executeWithoutResult(status -> {
            try {
                walletService.withdraw(positionValue);
            } catch (Exception e) {
                System.err.println("Failed to withdraw from wallet: " + e.getMessage());
                // Transaction will roll back automatically
                throw new RuntimeException("Wallet withdrawal failed", e);
            }
        });
        
        position = new Position(type, entryPrice, System.currentTimeMillis(), BOT_QUANTITY);
        botStatus = "POSITION_OPEN";
        
        // Set position timer
        positionTimer = new Timer();
        positionTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                closePosition("Time Limit Exceeded");
            }
        }, POSITION_TIME_LIMIT_MS);
    }
    
    private synchronized void logTrade(String type, double entryPrice, double exitPrice, double pnl, String status) {
        TradeRecord tradeRecord = new TradeRecord(System.currentTimeMillis(), type, entryPrice, exitPrice, pnl, status);
        tradeLog.add(tradeRecord);
        
        totalPnl += pnl;
        numTrades++;
        if (pnl > 0) {
            numWins++;
        }
    }
    
    /**
     * Calculates momentum based on short-term and long-term price averages.
     * Positive momentum suggests upward trend, negative for downward.
     */
    private synchronized double calculateMomentum() {
        if (priceHistory.size() < MOMENTUM_LONG_AVG_PERIOD) {
            return 0.0;
        }
        
        double shortSum = 0.0;
        double longSum = 0.0;
        
        // Calculate short average (last N prices)
        for (int i = priceHistory.size() - MOMENTUM_SHORT_AVG_PERIOD; i < priceHistory.size(); i++) {
            shortSum += priceHistory.get(i);
        }
        double shortAvg = shortSum / MOMENTUM_SHORT_AVG_PERIOD;
        
        // Calculate long average (last N prices)
        for (int i = priceHistory.size() - MOMENTUM_LONG_AVG_PERIOD; i < priceHistory.size(); i++) {
            longSum += priceHistory.get(i);
        }
        double longAvg = longSum / MOMENTUM_LONG_AVG_PERIOD;
        
        // Return relative difference (normalized momentum)
        return (shortAvg - longAvg) / longAvg;
    }
    
    /**
     * Calculates the Volume Ratio (Current Volume / Average of last 20 volumes).
     * @param currentVolume The volume of the current candle/tick
     * @return The ratio (e.g., 2.0 means volume is double the average)
     */
    private synchronized double calculateVolumeRatio(double currentVolume) {
        if (volumeHistory.size() < VOLUME_AVG_PERIOD) {
            return 1.0; // Not enough data yet, assume normal volume
        }

        double sum = 0.0;
        // Calculate average of the last N volumes
        // Note: We look at the history, excluding the current one we just passed in for the average
        int limit = Math.min(volumeHistory.size(), VOLUME_AVG_PERIOD);
        for (int i = 0; i < limit; i++) {
            sum += volumeHistory.get(volumeHistory.size() - 1 - i);
        }
        
        double avgVolume = sum / limit;
        
        // Prevent division by zero
        if (avgVolume == 0) return 1.0;
        
        return currentVolume / avgVolume;
    }
    
    /**
     * Main trading strategy executed on each price tick.
     * Implements high-frequency scalping with momentum-based entries.
     */
    private synchronized void tradingStrategy(double volume) {
        if (botStatus.equals("STOPPED") || currentPrice == 0 || 
            priceHistory.size() < MOMENTUM_LONG_AVG_PERIOD) {
            return; // Not ready to trade
        }
        
        // Position Management (Exit Logic)
        if (position != null) {
            manageOpenPosition();
        }
        // Entry Logic (when no position is open)
        else if (botStatus.equals("RUNNING")) {
            checkForEntry(volume);
        }
    }
    
    /**
     * Manages an open position: updates trailing stop and checks exit conditions.
     */
    private synchronized void manageOpenPosition() {
        if (position == null) return;
        
        double pnl = (currentPrice - position.entryPrice) * 
                     (position.type.equals("LONG") ? 1 : -1) * position.quantity;
        double priceChangePercent = pnl / (position.entryPrice * position.quantity);
        
        long currentTime = System.currentTimeMillis();
        long timeElapsed = currentTime - position.entryTime;
        
        // Update trailing stop value
        if (position.type.equals("LONG")) {
            position.trailingStopValue = Math.max(
                position.trailingStopValue, 
                currentPrice * (1 - TRAILING_STOP_PERCENT)
            );
        } else { // SHORT
            position.trailingStopValue = Math.min(
                position.trailingStopValue, 
                currentPrice * (1 + TRAILING_STOP_PERCENT)
            );
        }
        
        // Determine active stop loss (more protective: initial or trailing)
        double activeStopLoss = position.type.equals("LONG") 
            ? Math.max(position.initialStopLoss, position.trailingStopValue)
            : Math.min(position.initialStopLoss, position.trailingStopValue);
        
        // Check exit conditions
        
        // 1. Profit target hit
        if (priceChangePercent >= PROFIT_TARGET_PERCENT) {
            closePosition("Profit Target");
            return;
        }
        
        // 2. Stop loss hit (initial or trailing)
        if (position.type.equals("LONG") && currentPrice <= activeStopLoss) {
            closePosition("Stop Loss");
            return;
        } else if (position.type.equals("SHORT") && currentPrice >= activeStopLoss) {
            closePosition("Stop Loss");
            return;
        }
        
        // 3. Time limit exceeded
        if (timeElapsed >= POSITION_TIME_LIMIT_MS) {
            closePosition("Time Limit");
            return;
        }
    }
    
    /**
     * Checks for entry signals based on momentum.
     */
    private synchronized void checkForEntry(double currentVolume) {
        double momentum = calculateMomentum();
        double volumeRatio = calculateVolumeRatio(currentVolume);
        
        // Logic: Only trade if Momentum exists AND Volume is spiking
        boolean isVolumeHighEnough = volumeRatio >= VOLUME_SPIKE_THRESHOLD;

        if (momentum > MOMENTUM_THRESHOLD && isVolumeHighEnough) {
            System.out.println("Valid LONG Entry: Momentum " + momentum + " | Vol Ratio: " + volumeRatio);
            openPosition("LONG");
        }
        else if (momentum < -MOMENTUM_THRESHOLD && isVolumeHighEnough) {
            System.out.println("Valid SHORT Entry: Momentum " + momentum + " | Vol Ratio: " + volumeRatio);
            openPosition("SHORT");
        } 
        else if (Math.abs(momentum) > MOMENTUM_THRESHOLD && !isVolumeHighEnough) {
            System.out.println("Skipped Trade: Momentum is good, but Volume Ratio (" + String.format("%.2f", volumeRatio) + ") is too low.");
        }
    }
}