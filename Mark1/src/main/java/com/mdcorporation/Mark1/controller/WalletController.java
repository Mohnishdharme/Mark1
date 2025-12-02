package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.service.WalletService;
import com.mdcorporation.Mark1.entity.TradeHistory;
import com.mdcorporation.Mark1.repository.TradeHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/wallet")
public class WalletController {
    
    @Autowired
    private WalletService walletService;
    
    @Autowired
    private TradeHistoryRepository tradeHistoryRepository;
    
    // Default user ID for demo purposes
    private static final Long DEFAULT_USER_ID = 1L;
    
    @GetMapping("/info")
    @ResponseBody
    public WalletService.WalletInfo getWalletInfo() {
        return walletService.getWalletInfo();
    }
    
    @GetMapping("/balance")
    @ResponseBody
    public WalletService.WalletInfo getWalletBalance() {
        return walletService.getWalletInfo();
    }
    
    @PostMapping("/deposit")
    @ResponseBody
    public ResponseEntity<String> deposit(@RequestParam double amount) {
        if (amount <= 0) {
            return ResponseEntity.badRequest().body("Invalid amount");
        }
        
        walletService.deposit(amount);
        return ResponseEntity.ok("Deposit successful. New balance: $" + String.format("%.2f", walletService.getAvailableBalance()));
    }
    
    @PostMapping("/withdraw")
    @ResponseBody
    public ResponseEntity<String> withdraw(@RequestParam double amount) {
        if (amount <= 0) {
            return ResponseEntity.badRequest().body("Invalid amount");
        }
        
        boolean success = walletService.withdraw(amount);
        if (success) {
            return ResponseEntity.ok("Withdrawal successful. New balance: $" + String.format("%.2f", walletService.getAvailableBalance()));
        } else {
            return ResponseEntity.badRequest().body("Insufficient funds or invalid amount");
        }
    }
    
    @GetMapping("/trade-history")
    @ResponseBody
    public List<TradeHistory> getTradeHistory() {
        return tradeHistoryRepository.findByUserIdOrderByTimestampDesc(DEFAULT_USER_ID);
    }
    
    @GetMapping("/trade-history/count")
    @ResponseBody
    public long getTradeHistoryCount() {
        return tradeHistoryRepository.countByUserId(DEFAULT_USER_ID);
    }
    
    @GetMapping("/trade-history/total-pnl")
    @ResponseBody
    public Double getTotalPnl() {
        return tradeHistoryRepository.sumPnlByUserId(DEFAULT_USER_ID);
    }
    
    @GetMapping("/trade-history/win-rate")
    @ResponseBody
    public Double getWinRate() {
        List<TradeHistory> trades = tradeHistoryRepository.findByUserIdOrderByTimestampDesc(DEFAULT_USER_ID);
        if (trades.isEmpty()) {
            return 0.0;
        }
        
        long winningTrades = trades.stream()
            .filter(trade -> trade.getPnl().compareTo(java.math.BigDecimal.ZERO) >= 0)
            .count();
        
        return (double) winningTrades / trades.size() * 100;
    }
    
    @GetMapping("/trade-history/filter")
    @ResponseBody
    public List<TradeHistory> getFilteredTradeHistory(@RequestParam(required = false, defaultValue = "BOTH") String type) {
        List<TradeHistory> trades = tradeHistoryRepository.findByUserIdOrderByTimestampDesc(DEFAULT_USER_ID);
        
        if ("LONG".equals(type)) {
            return trades.stream()
                .filter(trade -> "LONG".equals(trade.getTradeType()))
                .collect(java.util.stream.Collectors.toList());
        } else if ("SHORT".equals(type)) {
            return trades.stream()
                .filter(trade -> "SHORT".equals(trade.getTradeType()))
                .collect(java.util.stream.Collectors.toList());
        } else {
            return trades;
        }
    }
    
    // Test endpoint to verify TradeHistoryRepository is working
    @GetMapping("/test")
    @ResponseBody
    public String testTradeHistoryRepository() {
        try {
            List<TradeHistory> trades = tradeHistoryRepository.findAll();
            return "TradeHistoryRepository is working. Found " + trades.size() + " trades.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
    
    // Test endpoint to verify TradeHistoryRepository count is working
    @GetMapping("/test/count")
    @ResponseBody
    public String testTradeHistoryRepositoryCount() {
        try {
            long count = tradeHistoryRepository.count();
            return "TradeHistoryRepository count is working. Found " + count + " trades.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}