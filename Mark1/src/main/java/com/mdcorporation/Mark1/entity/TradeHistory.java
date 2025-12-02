package com.mdcorporation.Mark1.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "timestamp")
    private LocalDateTime timestamp;
    
    @Column(name = "trade_type")
    private String tradeType; // LONG/SHORT
    
    @Column(name = "entry_price", precision = 19, scale = 2)
    private BigDecimal entryPrice;
    
    @Column(name = "exit_price", precision = 19, scale = 2)
    private BigDecimal exitPrice;
    
    @Column(name = "pnl", precision = 19, scale = 2)
    private BigDecimal pnl;
    
    @Column(name = "status")
    private String status; // PROFIT, STOP_LOSS, TRAILING_STOP, TIME_LIMIT, MANUAL
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "symbol")
    private String symbol;
    
    @Column(name = "quantity")
    private Integer quantity;
    
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}