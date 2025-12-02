package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.service.BinanceTradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/trade")
public class TradeController {
    
    @Autowired
    private BinanceTradeService binanceTradeService;
    
    /**
     * Place a limit order
     * @param orderRequest Order details (symbol, side, quantity, price)
     * @return API response
     */
    @PostMapping("/limit")
    public ResponseEntity<Map<String, Object>> placeLimitOrder(@RequestBody Map<String, Object> orderRequest) {
        try {
            String symbol = (String) orderRequest.get("symbol");
            String side = (String) orderRequest.get("side");
            double quantity = Double.parseDouble(orderRequest.get("quantity").toString());
            double price = Double.parseDouble(orderRequest.get("price").toString());
            
            Map<String, Object> result = binanceTradeService.placeLimitOrder(symbol, side, quantity, price);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResult = Map.of(
                "success", false,
                "message", "Error placing limit order: " + e.getMessage(),
                "data", null
            );
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
    
    /**
     * Place a stop loss order
     * @param orderRequest Order details (symbol, side, stopPrice)
     * @return API response
     */
    @PostMapping("/stop-loss")
    public ResponseEntity<Map<String, Object>> placeStopLossOrder(@RequestBody Map<String, Object> orderRequest) {
        try {
            String symbol = (String) orderRequest.get("symbol");
            String side = (String) orderRequest.get("side");
            double stopPrice = Double.parseDouble(orderRequest.get("stopPrice").toString());
            
            Map<String, Object> result = binanceTradeService.placeStopLossOrder(symbol, side, stopPrice);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResult = Map.of(
                "success", false,
                "message", "Error placing stop loss order: " + e.getMessage(),
                "data", null
            );
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
    
    /**
     * Place a take profit order
     * @param orderRequest Order details (symbol, side, takeProfitPrice)
     * @return API response
     */
    @PostMapping("/take-profit")
    public ResponseEntity<Map<String, Object>> placeTakeProfitOrder(@RequestBody Map<String, Object> orderRequest) {
        try {
            String symbol = (String) orderRequest.get("symbol");
            String side = (String) orderRequest.get("side");
            double takeProfitPrice = Double.parseDouble(orderRequest.get("takeProfitPrice").toString());
            
            Map<String, Object> result = binanceTradeService.placeTakeProfitOrder(symbol, side, takeProfitPrice);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResult = Map.of(
                "success", false,
                "message", "Error placing take profit order: " + e.getMessage(),
                "data", null
            );
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
    
    /**
     * Set leverage for a symbol
     * @param request Leverage details (symbol, leverage)
     * @return API response
     */
    @PostMapping("/leverage")
    public ResponseEntity<Map<String, Object>> setLeverage(@RequestBody Map<String, Object> request) {
        try {
            String symbol = (String) request.get("symbol");
            int leverage = Integer.parseInt(request.get("leverage").toString());
            
            Map<String, Object> result = binanceTradeService.setLeverage(symbol, leverage);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResult = Map.of(
                "success", false,
                "message", "Error setting leverage: " + e.getMessage(),
                "data", null
            );
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
    
    /**
     * Get current market price for a symbol
     * @param symbol Trading pair (e.g., "ETHUSDT")
     * @return Current price
     */
    @GetMapping("/price")
    public ResponseEntity<Map<String, Object>> getCurrentPrice(@RequestParam String symbol) {
        try {
            Map<String, Object> result = binanceTradeService.getCurrentPrice(symbol);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> errorResult = Map.of(
                "success", false,
                "message", "Error retrieving price: " + e.getMessage(),
                "data", null
            );
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
}