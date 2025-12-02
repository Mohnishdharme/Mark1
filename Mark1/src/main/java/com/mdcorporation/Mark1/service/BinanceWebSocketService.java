package com.mdcorporation.Mark1.service;

import org.springframework.stereotype.Service;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;
import org.json.JSONException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class BinanceWebSocketService {
    
    private final Map<String, WebSocketClient> clients = new ConcurrentHashMap<>();
    private final Map<String, Double> currentPrices = new ConcurrentHashMap<>();
    private final List<PriceUpdateListener> listeners = new CopyOnWriteArrayList<>();
    private final List<PriceVolumeUpdateListener> volumeListeners = new CopyOnWriteArrayList<>();
    private boolean reconnecting = false;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    // Default symbol to monitor
    private String currentSymbol = "ethusdt";
    
    public interface PriceUpdateListener {
        void onPriceUpdate(String symbol, double price);
    }

    // Add a new interface for price and volume updates
    public interface PriceVolumeUpdateListener {
        void onPriceVolumeUpdate(String symbol, double price, double volume);
    }
    
    public void addPriceUpdateListener(PriceUpdateListener listener) {
        listeners.add(listener);
    }

    // Add method to add volume listeners
    public void addPriceVolumeUpdateListener(PriceVolumeUpdateListener listener) {
        volumeListeners.add(listener);
    }
    
    public void removePriceUpdateListener(PriceUpdateListener listener) {
        listeners.remove(listener);
    }
    
    // Remove automatic connection on startup
    public void connectToBinance() {
        // This method is now deprecated, use connectToSymbol instead
        connectToSymbol(currentSymbol);
    }
    
    public void connectToSymbol(String symbol) {
        try {
            // Close existing connection if any
            if (clients.containsKey(currentSymbol)) {
                WebSocketClient oldClient = clients.get(currentSymbol);
                if (oldClient != null && oldClient.isOpen()) {
                    oldClient.close();
                }
                clients.remove(currentSymbol);
            }
            
            // Update current symbol
            currentSymbol = symbol.toLowerCase();
            
            // Connect to Binance Futures WebSocket
            String url = "wss://fstream.binance.com/ws/" + currentSymbol + "@aggTrade";
            
            System.out.println("Attempting to connect to Binance WebSocket for symbol: " + currentSymbol + " at URL: " + url);
            
            WebSocketClient priceWebSocketClient = new WebSocketClient(new URI(url)) {
                @Override
                public void onMessage(String message) {
                    try {
                        JSONObject json = new JSONObject(message);
                        
                        // Extract price and volume from the aggTrade stream
                        if (json.has("p") && json.has("q")) {
                            double currentPrice = Double.parseDouble(json.getString("p"));
                            double currentVolume = Double.parseDouble(json.getString("q"));
                            currentPrices.put(currentSymbol, currentPrice);
                            
                            // Log price and volume updates for debugging
                            System.out.println("Price update for " + currentSymbol + ": $" + String.format("%.2f", currentPrice) + 
                                              " | Volume: " + String.format("%.2f", currentVolume));
                            
                            // Notify all price listeners (for backward compatibility)
                            for (PriceUpdateListener listener : listeners) {
                                listener.onPriceUpdate(currentSymbol, currentPrice);
                            }
                            
                            // Notify all price/volume listeners
                            for (PriceVolumeUpdateListener listener : volumeListeners) {
                                listener.onPriceVolumeUpdate(currentSymbol, currentPrice, currentVolume);
                            }
                        } else if (json.has("c")) {
                            // Fallback to ticker stream data if aggTrade fields are not present
                            double currentPrice = json.getDouble("c");
                            currentPrices.put(currentSymbol, currentPrice);
                            
                            // Log price updates for debugging
                            System.out.println("Price update for " + currentSymbol + ": $" + String.format("%.2f", currentPrice));
                            
                            // Notify all listeners
                            for (PriceUpdateListener listener : listeners) {
                                listener.onPriceUpdate(currentSymbol, currentPrice);
                            }
                            
                            // Notify volume listeners with 0 volume as fallback
                            for (PriceVolumeUpdateListener listener : volumeListeners) {
                                listener.onPriceVolumeUpdate(currentSymbol, currentPrice, 0.0);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error processing WebSocket message: " + e.getMessage());
                    }
                }

                @Override
                public void onOpen(ServerHandshake handshake) {
                    System.out.println("WebSocket connection established for " + currentSymbol);
                    reconnecting = false;
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    System.out.println("WebSocket connection closed for " + currentSymbol + " with status: " + code + ", reason: " + reason);
                    clients.remove(currentSymbol);
                    
                    // Always attempt to reconnect regardless of close status
                    handleReconnect();
                }

                @Override
                public void onError(Exception ex) {
                    System.err.println("WebSocket transport error for " + currentSymbol + ": " + ex.getMessage());
                    ex.printStackTrace();
                    handleReconnect();
                }
            };
            
            // Set connection timeout
            priceWebSocketClient.setConnectionLostTimeout(30);
            priceWebSocketClient.connect();
            
            clients.put(currentSymbol, priceWebSocketClient);
            System.out.println("Connected to Binance WebSocket for " + currentSymbol);
            reconnecting = false;
            
        } catch (Exception e) {
            System.err.println("Error connecting to Binance WebSocket for symbol " + currentSymbol + ": " + e.getMessage());
            e.printStackTrace();
            handleReconnect();
        }
    }
    
    public Double getCurrentPrice(String symbol) {
        return currentPrices.get(symbol.toLowerCase());
    }
    
    public void setCurrentSymbol(String symbol) {
        System.out.println("Setting current symbol from " + currentSymbol + " to " + symbol);
        if (!symbol.equals(currentSymbol)) {
            connectToSymbol(symbol);
        }
    }
    
    public String getCurrentSymbol() {
        return currentSymbol;
    }

    private void handleReconnect() {
        if (!reconnecting) {
            reconnecting = true;
            System.out.println("Attempting to reconnect to Binance WebSocket for " + currentSymbol + " in 5 seconds...");
            
            // Schedule reconnection with fixed delay
            scheduler.schedule(() -> {
                try {
                    reconnecting = false; // Reset before attempting reconnection
                    connectToSymbol(currentSymbol);
                } catch (Exception e) {
                    System.err.println("Reconnection failed for " + currentSymbol + ": " + e.getMessage());
                    reconnecting = false;
                }
            }, 5, TimeUnit.SECONDS);
        }
    }
}