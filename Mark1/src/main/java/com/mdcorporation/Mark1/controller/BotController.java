package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.service.TradingBotService;
import com.mdcorporation.Mark1.service.CandleDataService;
import com.mdcorporation.Mark1.service.GeminiService;
import com.mdcorporation.Mark1.service.IndicatorService;
import com.mdcorporation.Mark1.dto.ScalperDecision;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class BotController {
    
    @Autowired
    private TradingBotService tradingBotService;
    
    @Autowired
    private CandleDataService candleDataService;
    
    @Autowired
    private GeminiService geminiService;
    
    @Autowired
    private IndicatorService indicatorService;
    
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }
    
    @GetMapping("/dashboard-simple.html")
    public String simpleDashboard() {
        return "forward:/index.html";
    }
    
    @GetMapping("/api/bot/state")
    @ResponseBody
    public TradingBotService.BotState getBotState() {
        return tradingBotService.getBotState();
    }
    
    @PostMapping("/api/bot/start")
    @ResponseBody
    public ResponseEntity<String> startBot() {
        tradingBotService.startBot();
        return ResponseEntity.ok("Bot started");
    }
    
    @PostMapping("/api/bot/stop")
    @ResponseBody
    public ResponseEntity<String> stopBot() {
        tradingBotService.stopBot();
        return ResponseEntity.ok("Bot stopped");
    }
    
    @PostMapping("/api/bot/close")
    @ResponseBody
    public ResponseEntity<String> closePosition() {
        tradingBotService.closePosition();
        return ResponseEntity.ok("Position closed");
    }
    
    @PostMapping("/api/price")
    @ResponseBody
    public ResponseEntity<String> updatePrice(@RequestParam double price) {
        tradingBotService.updatePrice(price);
        return ResponseEntity.ok("Price updated to: " + price);
    }
    
    @PostMapping("/api/crypto/symbol")
    @ResponseBody
    public ResponseEntity<String> setCryptoSymbol(@RequestParam String symbol) {
        tradingBotService.setCryptoSymbol(symbol);
        return ResponseEntity.ok("Symbol set to: " + symbol);
    }
    
    @GetMapping("/api/candles/1m")
    @ResponseBody
    public ResponseEntity<List<CandleDataService.Candle>> getOneMinuteCandles() {
        return ResponseEntity.ok(candleDataService.getOneMinuteCandles());
    }
    
    @GetMapping("/api/candles/15m")
    @ResponseBody
    public ResponseEntity<List<CandleDataService.Candle>> getFifteenMinuteCandles() {
        return ResponseEntity.ok(candleDataService.getFifteenMinuteCandles());
    }
    
    // New endpoint to get Gemini AI decision based on current candle data
    @PostMapping("/api/gemini/decision")
    @ResponseBody
    public ResponseEntity<ScalperDecision> getGeminiDecision() {
        try {
            System.out.println("Getting Gemini decision...");
            
            // Get the latest 100 candles in the format expected by GeminiService
            List<List<Double>> geminiCandles1min = candleDataService.getOneMinuteCandlesForGemini();
            
            System.out.println("Retrieved " + geminiCandles1min.size() + " 1-minute candles for Gemini analysis");
            if (!geminiCandles1min.isEmpty()) {
                System.out.println("First 1-minute candle: " + geminiCandles1min.get(0));
                System.out.println("Last 1-minute candle: " + geminiCandles1min.get(geminiCandles1min.size() - 1));
            }
            
            // Get 15-minute candles in Gemini format
            List<List<Double>> geminiCandles15min = candleDataService.getFifteenMinuteCandlesForGemini();
            
            System.out.println("Retrieved " + geminiCandles15min.size() + " 15-minute candles for Gemini analysis");
            if (!geminiCandles15min.isEmpty()) {
                System.out.println("First 15-minute candle: " + geminiCandles15min.get(0));
                System.out.println("Last 15-minute candle: " + geminiCandles15min.get(geminiCandles15min.size() - 1));
            }
            
            // Validate we have exactly 100 candles for 1-minute data
            if (geminiCandles1min.size() != 100) {
                System.err.println("Incorrect number of 1-minute candles: " + geminiCandles1min.size());
                ScalperDecision errorDecision = new ScalperDecision();
                errorDecision.setSignal("ERROR");
                errorDecision.setReason("Need exactly 100 1-minute candles, but got " + geminiCandles1min.size());
                errorDecision.setPrediction_105("0.00");
                errorDecision.setSymbol("ETH/USDT");
                errorDecision.setSide("NONE");
                errorDecision.setType("NONE");
                errorDecision.setQuantity("0.000");
                errorDecision.setPrice("0.00");
                
                ScalperDecision.Params params = new ScalperDecision.Params();
                params.setStopLoss("0.00");
                params.setTakeProfit("0.00");
                params.setLeverage(0);
                errorDecision.setParams(params);
                
                return ResponseEntity.badRequest().body(errorDecision);
            }
            
            // Pad or truncate 15-minute data to exactly 100 candles
            if (geminiCandles15min.size() < 100) {
                // Pad with the first candle repeated at the beginning
                while (geminiCandles15min.size() < 100 && !geminiCandles15min.isEmpty()) {
                    geminiCandles15min.add(0, geminiCandles15min.get(0));
                }
            } else if (geminiCandles15min.size() > 100) {
                // Truncate to the last 100 candles
                geminiCandles15min = geminiCandles15min.subList(geminiCandles15min.size() - 100, geminiCandles15min.size());
            }
            
            // Validate we have exactly 100 candles for 15-minute data
            if (geminiCandles15min.size() != 100) {
                System.err.println("Could not adjust 15-minute candles to exactly 100: " + geminiCandles15min.size());
                ScalperDecision errorDecision = new ScalperDecision();
                errorDecision.setSignal("ERROR");
                errorDecision.setReason("Could not adjust 15-minute candles to exactly 100, got " + geminiCandles15min.size());
                errorDecision.setPrediction_105("0.00");
                errorDecision.setSymbol("ETH/USDT");
                errorDecision.setSide("NONE");
                errorDecision.setType("NONE");
                errorDecision.setQuantity("0.000");
                errorDecision.setPrice("0.00");
                
                ScalperDecision.Params params = new ScalperDecision.Params();
                params.setStopLoss("0.00");
                params.setTakeProfit("0.00");
                params.setLeverage(0);
                errorDecision.setParams(params);
                
                return ResponseEntity.badRequest().body(errorDecision);
            }
            
            // Validate candle format for both timeframes
            for (List<Double> candle : geminiCandles1min) {
                if (candle == null || candle.size() != 5) {
                    System.err.println("Invalid 1-minute candle format: " + candle);
                    ScalperDecision errorDecision = new ScalperDecision();
                    errorDecision.setSignal("ERROR");
                    errorDecision.setReason("Invalid 1-minute candle format");
                    errorDecision.setPrediction_105("0.00");
                    errorDecision.setSymbol("ETH/USDT");
                    errorDecision.setSide("NONE");
                    errorDecision.setType("NONE");
                    errorDecision.setQuantity("0.000");
                    errorDecision.setPrice("0.00");
                    
                    ScalperDecision.Params params = new ScalperDecision.Params();
                    params.setStopLoss("0.00");
                    params.setTakeProfit("0.00");
                    params.setLeverage(0);
                    errorDecision.setParams(params);
                    
                    return ResponseEntity.badRequest().body(errorDecision);
                }
            }
            
            for (List<Double> candle : geminiCandles15min) {
                if (candle == null || candle.size() != 5) {
                    System.err.println("Invalid 15-minute candle format: " + candle);
                    ScalperDecision errorDecision = new ScalperDecision();
                    errorDecision.setSignal("ERROR");
                    errorDecision.setReason("Invalid 15-minute candle format");
                    errorDecision.setPrediction_105("0.00");
                    errorDecision.setSymbol("ETH/USDT");
                    errorDecision.setSide("NONE");
                    errorDecision.setType("NONE");
                    errorDecision.setQuantity("0.000");
                    errorDecision.setPrice("0.00");
                    
                    ScalperDecision.Params params = new ScalperDecision.Params();
                    params.setStopLoss("0.00");
                    params.setTakeProfit("0.00");
                    params.setLeverage(0);
                    errorDecision.setParams(params);
                    
                    return ResponseEntity.badRequest().body(errorDecision);
                }
            }
            
            // Get decision from GeminiService with both 1-minute and 15-minute data
            System.out.println("Sending request to GeminiService with both 1-minute and 15-minute data...");
            ScalperDecision decision = geminiService.getScalperDecision(geminiCandles1min, geminiCandles15min);
            
            System.out.println("Received decision from GeminiService: " + decision.getSignal());
            
            return ResponseEntity.ok(decision);
        } catch (Exception e) {
            System.err.println("Error getting Gemini decision: " + e.getMessage());
            e.printStackTrace();
            
            // Return error response
            ScalperDecision errorDecision = new ScalperDecision();
            errorDecision.setSignal("ERROR");
            errorDecision.setReason("Internal server error: " + e.getMessage());
            errorDecision.setPrediction_105("0.00");
            errorDecision.setSymbol("ETH/USDT");
            errorDecision.setSide("NONE");
            errorDecision.setType("NONE");
            errorDecision.setQuantity("0.000");
            errorDecision.setPrice("0.00");
            
            ScalperDecision.Params params = new ScalperDecision.Params();
            params.setStopLoss("0.00");
            params.setTakeProfit("0.00");
            params.setLeverage(0);
            errorDecision.setParams(params);
            
            return ResponseEntity.internalServerError().body(errorDecision);
        }
    }
}