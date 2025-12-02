package com.mdcorporation.Mark1.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "session_settings")
public class SessionSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "session_name", unique = true, nullable = false)
    private String sessionName;
    
    @Column(name = "time_frame", nullable = false)
    private String timeFrame;
    
    @Column(name = "trading_allowed")
    private boolean tradingAllowed;
    
    @Column(name = "max_trades")
    private int maxTrades;
    
    @Column(name = "position_size")
    private String positionSize;
    
    @Column(name = "reason")
    private String reason;
    
    // Constructors
    public SessionSettings() {}
    
    public SessionSettings(String sessionName, String timeFrame, boolean tradingAllowed, int maxTrades, String positionSize, String reason) {
        this.sessionName = sessionName;
        this.timeFrame = timeFrame;
        this.tradingAllowed = tradingAllowed;
        this.maxTrades = maxTrades;
        this.positionSize = positionSize;
        this.reason = reason;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSessionName() {
        return sessionName;
    }
    
    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }
    
    public String getTimeFrame() {
        return timeFrame;
    }
    
    public void setTimeFrame(String timeFrame) {
        this.timeFrame = timeFrame;
    }
    
    public boolean isTradingAllowed() {
        return tradingAllowed;
    }
    
    public void setTradingAllowed(boolean tradingAllowed) {
        this.tradingAllowed = tradingAllowed;
    }
    
    public int getMaxTrades() {
        return maxTrades;
    }
    
    public void setMaxTrades(int maxTrades) {
        this.maxTrades = maxTrades;
    }
    
    public String getPositionSize() {
        return positionSize;
    }
    
    public void setPositionSize(String positionSize) {
        this.positionSize = positionSize;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}