package com.mdcorporation.Mark1.dto;

import java.util.List;

public class ScalperRequest {
    private List<List<Double>> candles;

    // Default constructor
    public ScalperRequest() {}

    // Constructor with parameters
    public ScalperRequest(List<List<Double>> candles) {
        this.candles = candles;
    }

    // Getter and setter
    public List<List<Double>> getCandles() {
        return candles;
    }

    public void setCandles(List<List<Double>> candles) {
        this.candles = candles;
    }
}