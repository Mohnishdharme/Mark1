package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.service.BinanceTradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/binance")
public class BinanceTradeController {
    
    @Autowired
    private BinanceTradeService binanceTradeService;
    
    /**
     * Set leverage for a symbol
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param leverage Leverage level (e.g., 1-125)
     * @return API response
     */
    @PostMapping("/leverage")
    public ResponseEntity<Map<String, Object>> setLeverage(
            @RequestParam String symbol,
            @RequestParam int leverage) {
        Map<String, Object> result = binanceTradeService.setLeverage(symbol, leverage);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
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
    @PostMapping("/order/limit")
    public ResponseEntity<Map<String, Object>> placeLimitOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam double quantity,
            @RequestParam double price) {
        Map<String, Object> result = binanceTradeService.placeLimitOrder(symbol, side, quantity, price);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    /**
     * Place a stop loss order
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param side Order side ("BUY" or "SELL")
     * @param stopPrice Stop price
     * @return API response
     */
    @PostMapping("/order/stop-loss")
    public ResponseEntity<Map<String, Object>> placeStopLossOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam double stopPrice) {
        Map<String, Object> result = binanceTradeService.placeStopLossOrder(symbol, side, stopPrice);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    /**
     * Place a take profit order
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @param side Order side ("BUY" or "SELL")
     * @param stopPrice Take profit price
     * @return API response
     */
    @PostMapping("/order/take-profit")
    public ResponseEntity<Map<String, Object>> placeTakeProfitOrder(
            @RequestParam String symbol,
            @RequestParam String side,
            @RequestParam double stopPrice) {
        Map<String, Object> result = binanceTradeService.placeTakeProfitOrder(symbol, side, stopPrice);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    /**
     * Get current market price for a symbol
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @return Current price
     */
    @GetMapping("/price")
    public ResponseEntity<Map<String, Object>> getCurrentPrice(@RequestParam String symbol) {
        Map<String, Object> result = binanceTradeService.getCurrentPrice(symbol);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}