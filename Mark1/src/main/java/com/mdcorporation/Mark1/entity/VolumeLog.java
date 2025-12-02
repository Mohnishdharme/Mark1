package com.mdcorporation.Mark1.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "volume_logs")
public class VolumeLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal volume;
    
    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal volumeMA;
    
    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal volumeRatio;
    
    @Column(nullable = false)
    private Boolean isBarClosed;
    
    @Column(nullable = false)
    private Integer volumeHistorySize;
    
    @Column(precision = 20, scale = 8)
    private BigDecimal volumeRate;
    
    // Constructors
    public VolumeLog() {
    }
    
    public VolumeLog(String symbol, LocalDateTime timestamp, BigDecimal volume, 
                     BigDecimal volumeMA, BigDecimal volumeRatio, Boolean isBarClosed, 
                     Integer volumeHistorySize, BigDecimal volumeRate) {
        this.symbol = symbol;
        this.timestamp = timestamp;
        this.volume = volume;
        this.volumeMA = volumeMA;
        this.volumeRatio = volumeRatio;
        this.isBarClosed = isBarClosed;
        this.volumeHistorySize = volumeHistorySize;
        this.volumeRate = volumeRate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public BigDecimal getVolume() {
        return volume;
    }
    
    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }
    
    public BigDecimal getVolumeMA() {
        return volumeMA;
    }
    
    public void setVolumeMA(BigDecimal volumeMA) {
        this.volumeMA = volumeMA;
    }
    
    public BigDecimal getVolumeRatio() {
        return volumeRatio;
    }
    
    public void setVolumeRatio(BigDecimal volumeRatio) {
        this.volumeRatio = volumeRatio;
    }
    
    public Boolean getIsBarClosed() {
        return isBarClosed;
    }
    
    public void setIsBarClosed(Boolean isBarClosed) {
        this.isBarClosed = isBarClosed;
    }
    
    public Integer getVolumeHistorySize() {
        return volumeHistorySize;
    }
    
    public void setVolumeHistorySize(Integer volumeHistorySize) {
        this.volumeHistorySize = volumeHistorySize;
    }
    
    public BigDecimal getVolumeRate() {
        return volumeRate;
    }
    
    public void setVolumeRate(BigDecimal volumeRate) {
        this.volumeRate = volumeRate;
    }
}
