package com.mdcorporation.Mark1.service;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class CandleDataService {
    
    // CONFIGURATION
    private static final int MAX_CANDLES = 100;      // Keep exactly 100 candles for 1-minute timeframe
    private static final int MAX_15M_CANDLES = 30;   // Keep exactly 30 candles for 15-minute timeframe
    
    // DATA STRUCTURES: The "Sliding Windows"
    private final LinkedList<Candle> oneMinuteCandles = new LinkedList<>();
    private final LinkedList<Candle> fifteenMinuteCandles = new LinkedList<>();
    
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    private String currentSymbol = "ETHUSDT";
    
    public CandleDataService() {
        // Initialize the data and start the schedulers
        initializeData();
        startSchedulers();
    }
    
    /**
     * Set the current symbol to monitor
     */
    public void setSymbol(String symbol) {
        this.currentSymbol = symbol.toUpperCase();
        // Reinitialize data for the new symbol
        initializeData();
    }
    
    /**
     * Get the current symbol being monitored
     */
    public String getSymbol() {
        return this.currentSymbol;
    }
    
    /**
     * Initialize data by fetching initial candles
     */
    private void initializeData() {
        try {
            // Fetch initial data for 1-minute timeframe only
            fetchAndUpdateCandles("1m", oneMinuteCandles);
            // Fetch initial data for 15-minute timeframe
            fetchAndUpdateCandles("15m", fifteenMinuteCandles);
        } catch (Exception e) {
            System.err.println("Error initializing candle data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Start the schedulers for periodic updates
     */
    private void startSchedulers() {
        // Update 1-minute candles every 60 seconds
        scheduler.scheduleAtFixedRate(() -> {
            try {
                updateCandleList("1m", oneMinuteCandles);
            } catch (Exception e) {
                System.err.println("Error updating 1m candles: " + e.getMessage());
            }
        }, 60, 60, TimeUnit.SECONDS);
        
        // Update 15-minute candles every 900 seconds (15 minutes)
        scheduler.scheduleAtFixedRate(() -> {
            try {
                updateCandleList("15m", fifteenMinuteCandles);
            } catch (Exception e) {
                System.err.println("Error updating 15m candles: " + e.getMessage());
            }
        }, 900, 900, TimeUnit.SECONDS);
    }
    
    /**
     * Fetch and update a candle list
     */
    private void updateCandleList(String interval, LinkedList<Candle> candleList) {
        try {
            Candle latest = fetchLatestCandle(interval);
            if (latest != null) {
                // Check if this is actually a NEW candle (compare timestamps)
                if (candleList.isEmpty() || latest.timestamp > candleList.getLast().timestamp) {
                    candleList.addLast(latest); // Add new to End
                    
                    // If we have more than MAX_CANDLES, remove the Oldest (Top)
                    if (candleList.size() > MAX_CANDLES) {
                        candleList.removeFirst();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating candle list for interval " + interval + ": " + e.getMessage());
        }
    }
    
    /**
     * Fetch candles for a specific interval and update the list
     */
    private void fetchAndUpdateCandles(String interval, LinkedList<Candle> candleList) {
        try {
            // Use appropriate limit based on interval
            int limit = MAX_CANDLES;
            if ("15m".equals(interval)) {
                limit = MAX_15M_CANDLES;
            }
            
            String url = "https://fapi.binance.com/fapi/v1/klines?symbol=" + currentSymbol + "&interval=" + interval + "&limit=" + limit;
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonNode rootNode = objectMapper.readTree(response.body());
                
                candleList.clear(); // Clear existing to be safe
                
                // Parse each candle
                for (JsonNode candleNode : rootNode) {
                    if (candleNode.isArray() && candleNode.size() >= 5) {
                        long timestamp = candleNode.get(0).asLong();
                        String open = candleNode.get(1).asText();
                        String high = candleNode.get(2).asText();
                        String low = candleNode.get(3).asText();
                        String close = candleNode.get(4).asText();
                        
                        candleList.add(new Candle(timestamp, open, high, low, close));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching candles for interval " + interval + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Fetch the latest single candle for a specific interval
     */
    private Candle fetchLatestCandle(String interval) {
        try {
            String url = "https://fapi.binance.com/fapi/v1/klines?symbol=" + currentSymbol + "&interval=" + interval + "&limit=1";
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonNode rootNode = objectMapper.readTree(response.body());
                
                // Get the last (latest) candle
                if (rootNode.isArray() && rootNode.size() > 0) {
                    JsonNode candleNode = rootNode.get(rootNode.size() - 1);
                    if (candleNode.isArray() && candleNode.size() >= 5) {
                        long timestamp = candleNode.get(0).asLong();
                        String open = candleNode.get(1).asText();
                        String high = candleNode.get(2).asText();
                        String low = candleNode.get(3).asText();
                        String close = candleNode.get(4).asText();
                        
                        return new Candle(timestamp, open, high, low, close);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching latest candle for interval " + interval + ": " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Get the 1-minute candles
     */
    public List<Candle> getOneMinuteCandles() {
        return new LinkedList<>(oneMinuteCandles);
    }
    
    /**
     * Get the 15-minute candles
     */
    public List<Candle> getFifteenMinuteCandles() {
        return new LinkedList<>(fifteenMinuteCandles);
    }
    
    /**
     * Get the 1-minute candles in the format expected by GeminiService
     * Converts to List<List<Double>> where each inner list is [Open, High, Low, Close, Volume]
     */
    public List<List<Double>> getOneMinuteCandlesForGemini() {
        List<List<Double>> geminiCandles = new ArrayList<>();
        System.out.println("Converting " + oneMinuteCandles.size() + " candles to Gemini format");
        for (Candle candle : oneMinuteCandles) {
            List<Double> geminiCandle = new ArrayList<>();
            geminiCandle.add(Double.parseDouble(candle.open));
            geminiCandle.add(Double.parseDouble(candle.high));
            geminiCandle.add(Double.parseDouble(candle.low));
            geminiCandle.add(Double.parseDouble(candle.close));
            // For volume, we'll use a default value of 0 since the Candle class doesn't have volume data
            geminiCandle.add(0.0);
            geminiCandles.add(geminiCandle);
        }
        System.out.println("Converted to " + geminiCandles.size() + " Gemini format candles");
        if (!geminiCandles.isEmpty()) {
            System.out.println("First Gemini candle: " + geminiCandles.get(0));
            System.out.println("Last Gemini candle: " + geminiCandles.get(geminiCandles.size() - 1));
        }
        return geminiCandles;
    }
    
    /**
     * Get the 15-minute candles in the format expected by GeminiService
     * Converts to List<List<Double>> where each inner list is [Open, High, Low, Close, Volume]
     */
    public List<List<Double>> getFifteenMinuteCandlesForGemini() {
        List<List<Double>> geminiCandles = new ArrayList<>();
        System.out.println("Converting " + fifteenMinuteCandles.size() + " 15-minute candles to Gemini format");
        for (Candle candle : fifteenMinuteCandles) {
            List<Double> geminiCandle = new ArrayList<>();
            geminiCandle.add(Double.parseDouble(candle.open));
            geminiCandle.add(Double.parseDouble(candle.high));
            geminiCandle.add(Double.parseDouble(candle.low));
            geminiCandle.add(Double.parseDouble(candle.close));
            // For volume, we'll use a default value of 0 since the Candle class doesn't have volume data
            geminiCandle.add(0.0);
            geminiCandles.add(geminiCandle);
        }
        System.out.println("Converted to " + geminiCandles.size() + " Gemini format 15-minute candles");
        if (!geminiCandles.isEmpty()) {
            System.out.println("First Gemini 15-minute candle: " + geminiCandles.get(0));
            System.out.println("Last Gemini 15-minute candle: " + geminiCandles.get(geminiCandles.size() - 1));
        }
        return geminiCandles;
    }
    
    /**
     * Data class for Candle
     */
    public static class Candle {
        public long timestamp;
        public String open;
        public String high;
        public String low;
        public String close;
        
        public Candle(long timestamp, String open, String high, String low, String close) {
            this.timestamp = timestamp;
            this.open = open;
            this.high = high;
            this.low = low;
            this.close = close;
        }
        
        // Get formatted time string
        public String getFormattedTime() {
            return Instant.ofEpochMilli(timestamp).toString();
        }
    }
}