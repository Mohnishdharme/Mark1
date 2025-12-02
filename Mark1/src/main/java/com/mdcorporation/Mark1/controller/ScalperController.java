package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.dto.ScalperRequest;
import com.mdcorporation.Mark1.dto.ScalperDecision;
import com.mdcorporation.Mark1.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scalper")
@CrossOrigin(origins = "*") // Allow cross-origin requests for frontend
public class ScalperController {

    @Autowired
    private GeminiService geminiService;

    /**
     * Get trading decision from Gemini AI based on candle data
     * 
     * @param request ScalperRequest containing 100 candles with OHLCV data
     * @return ScalperDecision with trading signal
     */
    @PostMapping("/decision")
    public ResponseEntity<ScalperDecision> getScalperDecision(@RequestBody ScalperRequest request) {
        try {
            System.out.println("Received scalper decision request with " + 
                (request.getCandles() != null ? request.getCandles().size() : 0) + " candles");
            
            ScalperDecision decision = geminiService.getScalperDecision(request.getCandles());
            
            return ResponseEntity.ok(decision);
        } catch (Exception e) {
            System.err.println("Error processing scalper decision request: " + e.getMessage());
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