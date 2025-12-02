package com.mdcorporation.Mark1.dto;

public class ScalperDecision {
    private String signal;
    private String reason;
    private String prediction_105;
    private String symbol;
    private String side;
    private String type;
    private String quantity;
    private String price;
    private Params params;

    // Default constructor
    public ScalperDecision() {}

    // Constructor with parameters
    public ScalperDecision(String signal, String reason, String prediction_105, String symbol, 
                          String side, String type, String quantity, String price, Params params) {
        this.signal = signal;
        this.reason = reason;
        this.prediction_105 = prediction_105;
        this.symbol = symbol;
        this.side = side;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.params = params;
    }

    // Getters and setters
    public String getSignal() {
        return signal;
    }

    public void setSignal(String signal) {
        this.signal = signal;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPrediction_105() {
        return prediction_105;
    }

    public void setPrediction_105(String prediction_105) {
        this.prediction_105 = prediction_105;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public Params getParams() {
        return params;
    }

    public void setParams(Params params) {
        this.params = params;
    }

    public static class Params {
        private String stopLoss;
        private String takeProfit;
        private int leverage;

        // Default constructor
        public Params() {}

        // Constructor with parameters
        public Params(String stopLoss, String takeProfit, int leverage) {
            this.stopLoss = stopLoss;
            this.takeProfit = takeProfit;
            this.leverage = leverage;
        }

        // Getters and setters
        public String getStopLoss() {
            return stopLoss;
        }

        public void setStopLoss(String stopLoss) {
            this.stopLoss = stopLoss;
        }

        public String getTakeProfit() {
            return takeProfit;
        }

        public void setTakeProfit(String takeProfit) {
            this.takeProfit = takeProfit;
        }

        public int getLeverage() {
            return leverage;
        }

        public void setLeverage(int leverage) {
            this.leverage = leverage;
        }
    }
}