package com.mdcorporation.Mark1.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.HashMap;
import java.util.Map;

@Service
public class BinanceTradeService {
    
    // Configuration - In a production environment, these should be loaded from environment variables or secure configuration
    private static final String BASE_URL = "https://testnet.binancefuture.com";   // TESTNET base
    private static final String API_KEY = "7zhHWvaMkaJSOkKGC6MZYKmLYjLwHqntDfqJC7e9109eVy1nAsLyZBStFJxU64Kf";
    private static final String SECRET_KEY = "8Yyg3D4cjR4ajiW7FFgQfXh3C2fuUlTztwucAMFoRlrqjCKrGwB2TZGim7H3JLA9";
    
    /**
     * Set leverage for a symbol
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param leverage Leverage level (e.g., 1-125)
     * @return API response
     */
    public Map<String, Object> setLeverage(String symbol, int leverage) {
        Map<String, Object> result = new HashMap<>();
        try {
            long timestamp = System.currentTimeMillis();
            String query = "symbol=" + symbol +
                    "&leverage=" + leverage +
                    "&timestamp=" + timestamp;

            String signature = hmacSha256(query, SECRET_KEY);
            String url = BASE_URL + "/fapi/v1/leverage?" + query + "&signature=" + signature;

            HttpHeaders headers = new HttpHeaders();
            headers.add("X-MBX-APIKEY", API_KEY);

            RestTemplate client = new RestTemplate();
            HttpEntity<String> entity = new HttpEntity<>("", headers);

            ResponseEntity<String> response = client.exchange(url, HttpMethod.POST, entity, String.class);
            
            result.put("success", true);
            result.put("message", "Leverage set successfully");
            result.put("data", response.getBody());
            return result;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error setting leverage: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * Place a limit order
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param side Order side ("BUY" or "SELL")
     * @param quantity Order quantity
     * @param price Order price
     * @return API response
     */
    public Map<String, Object> placeLimitOrder(String symbol, String side, double quantity, double price) {
        Map<String, Object> result = new HashMap<>();
        try {
            long timestamp = System.currentTimeMillis();
            String query = "symbol=" + symbol +
                    "&side=" + side +
                    "&type=LIMIT" +
                    "&timeInForce=GTC" +
                    "&quantity=" + quantity +
                    "&price=" + price +
                    "&timestamp=" + timestamp;

            String signature = hmacSha256(query, SECRET_KEY);
            String url = BASE_URL + "/fapi/v1/order?" + query + "&signature=" + signature;

            HttpHeaders headers = new HttpHeaders();
            headers.add("X-MBX-APIKEY", API_KEY);

            RestTemplate client = new RestTemplate();
            HttpEntity<String> entity = new HttpEntity<>("", headers);

            ResponseEntity<String> response = client.exchange(url, HttpMethod.POST, entity, String.class);
            
            result.put("success", true);
            result.put("message", "Limit order placed successfully");
            result.put("data", response.getBody());
            return result;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error placing limit order: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * Place a stop loss order
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param side Order side ("BUY" or "SELL")
     * @param stopPrice Stop price
     * @return API response
     */
    public Map<String, Object> placeStopLossOrder(String symbol, String side, double stopPrice) {
        Map<String, Object> result = new HashMap<>();
        try {
            long timestamp = System.currentTimeMillis();
            String query = "symbol=" + symbol +
                    "&side=" + side +
                    "&type=STOP_MARKET" +
                    "&closePosition=true" +
                    "&stopPrice=" + stopPrice +
                    "&timestamp=" + timestamp;

            String signature = hmacSha256(query, SECRET_KEY);
            String url = BASE_URL + "/fapi/v1/order?" + query + "&signature=" + signature;

            HttpHeaders headers = new HttpHeaders();
            headers.add("X-MBX-APIKEY", API_KEY);

            RestTemplate client = new RestTemplate();
            HttpEntity<String> entity = new HttpEntity<>("", headers);

            ResponseEntity<String> response = client.exchange(url, HttpMethod.POST, entity, String.class);
            
            result.put("success", true);
            result.put("message", "Stop loss order placed successfully");
            result.put("data", response.getBody());
            return result;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error placing stop loss order: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * Place a take profit order
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param side Order side ("BUY" or "SELL")
     * @param stopPrice Take profit price
     * @return API response
     */
    public Map<String, Object> placeTakeProfitOrder(String symbol, String side, double stopPrice) {
        Map<String, Object> result = new HashMap<>();
        try {
            long timestamp = System.currentTimeMillis();
            String query = "symbol=" + symbol +
                    "&side=" + side +
                    "&type=TAKE_PROFIT_MARKET" +
                    "&closePosition=true" +
                    "&stopPrice=" + stopPrice +
                    "&timestamp=" + timestamp;

            String signature = hmacSha256(query, SECRET_KEY);
            String url = BASE_URL + "/fapi/v1/order?" + query + "&signature=" + signature;

            HttpHeaders headers = new HttpHeaders();
            headers.add("X-MBX-APIKEY", API_KEY);

            RestTemplate client = new RestTemplate();
            HttpEntity<String> entity = new HttpEntity<>("", headers);

            ResponseEntity<String> response = client.exchange(url, HttpMethod.POST, entity, String.class);
            
            result.put("success", true);
            result.put("message", "Take profit order placed successfully");
            result.put("data", response.getBody());
            return result;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error placing take profit order: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * Get current market price for a symbol
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @return Current price
     */
    public Map<String, Object> getCurrentPrice(String symbol) {
        Map<String, Object> result = new HashMap<>();
        try {
            RestTemplate rest = new RestTemplate();
            String response = rest.getForObject(BASE_URL + "/fapi/v1/ticker/price?symbol=" + symbol, String.class);
            
            result.put("success", true);
            result.put("message", "Price retrieved successfully");
            result.put("data", response);
            return result;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Error retrieving price: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * HMAC SHA256 signature utility
     */
    private String hmacSha256(String data, String secret) throws Exception {
        Mac hmacSha256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        hmacSha256.init(secretKey);
        return bytesToHex(hmacSha256.doFinal(data.getBytes()));
    }
    
    /**
     * Convert bytes to hex string
     */
    private String bytesToHex(byte[] hash) {
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}