package com.mdcorporation.Mark1.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@RestController
@RequestMapping("/binance")
public class BinanceTestController {

    private static final String BASE_URL = "https://testnet.binancefuture.com";   // TESTNET base

    private static final String API_KEY = "7zhHWvaMkaJSOkKGC6MZYKmLYjLwHqntDfqJC7e9109eVy1nAsLyZBStFJxU64Kf";
    private static final String SECRET_KEY = "8Yyg3D4cjR4ajiW7FFgQfXh3C2fuUlTztwucAMFoRlrqjCKrGwB2TZGim7H3JLA9";

    // ===== Set Leverage for Symbol ===== //
    @PostMapping("/leverage")
    public String setLeverage(@RequestParam String symbol, @RequestParam int leverage) {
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

            return "💹 LEVERAGE SET SUCCESSFULLY → " + response.getBody();
        } catch (Exception e) {
            return "❌ ERROR setting leverage: " + e.getMessage();
        }
    }

    // ===== ENTRY LIMIT ORDER ===== //
    @GetMapping("/limit-order")
    public String placeRealLimitOrder(
            @RequestParam String side,      // BUY / SELL
            @RequestParam double quantity,  // e.g. 0.01
            @RequestParam double price      // e.g. 2980.50
    ) {
        try {
            String symbol = "ETHUSDT";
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

            return "🚀 REAL LIMIT ORDER SENT\n" + response.getBody();
        } catch (Exception e) {
            return "❌ ERROR placing order: " + e.getMessage();
        }
    }

    // ===== STOP LOSS (STOP_MARKET) Order ===== //
    @PostMapping("/sl")
    public String placeStopLoss(
            @RequestParam String side,       // Opposite of entry side
            @RequestParam double stopPrice   // Trigger price
    ) {
        try {
            String symbol = "ETHUSDT";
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

            return "🛑 STOP-LOSS ORDER PLACED\n" + response.getBody();
        } catch (Exception e) {
            return "❌ ERROR placing SL: " + e.getMessage();
        }
    }

    // ===== TAKE PROFIT (TAKE_PROFIT_MARKET) Order ===== //
    @PostMapping("/tp")
    public String placeTakeProfit(
            @RequestParam String side,       // Opposite of entry side
            @RequestParam double stopPrice   // Trigger price
    ) {
        try {
            String symbol = "ETHUSDT";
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

            return "🎯 TAKE-PROFIT ORDER PLACED\n" + response.getBody();
        } catch (Exception e) {
            return "❌ ERROR placing TP: " + e.getMessage();
        }
    }

    // ===== CURRENT PRICE ===== //
    @GetMapping("/price")
    public String getPrice() {
        RestTemplate rest = new RestTemplate();
        return rest.getForObject(BASE_URL + "/fapi/v1/ticker/price?symbol=ETHUSDT", String.class);
    }

    // ===== SIGNATURE ===== //
    private String hmacSha256(String data, String secret) throws Exception {
        Mac hmacSha256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        hmacSha256.init(secretKey);
        return bytesToHex(hmacSha256.doFinal(data.getBytes()));
    }

    private String bytesToHex(byte[] hash) {
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
