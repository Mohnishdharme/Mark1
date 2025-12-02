-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS mark;
USE mark;

-- Create wallets table
CREATE TABLE IF NOT EXISTS wallets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL,
    available_balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    position_value DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create crypto_holdings table
CREATE TABLE IF NOT EXISTS crypto_holdings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    amount DECIMAL(19, 8) NOT NULL DEFAULT 0.00000000,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE
);

-- Create trade_history table
CREATE TABLE IF NOT EXISTS trade_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    trade_type VARCHAR(10) NOT NULL, -- LONG/SHORT
    entry_price DECIMAL(19, 2) NOT NULL,
    exit_price DECIMAL(19, 2),
    pnl DECIMAL(19, 2),
    status VARCHAR(20) NOT NULL, -- PROFIT, STOP_LOSS, TRAILING_STOP, TIME_LIMIT, MANUAL
    user_id BIGINT NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    quantity INT NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_symbol (symbol)
);

-- Create session_settings table
CREATE TABLE IF NOT EXISTS session_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_name VARCHAR(20) UNIQUE NOT NULL,
    time_frame VARCHAR(20) NOT NULL,
    trading_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    max_trades INT NOT NULL DEFAULT 0,
    position_size VARCHAR(10) NOT NULL DEFAULT '',
    reason VARCHAR(255) NOT NULL DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create volume_logs table
CREATE TABLE IF NOT EXISTS volume_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(10) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    volume DECIMAL(20, 8) NOT NULL,
    volume_ma DECIMAL(20, 8) NOT NULL,
    volume_ratio DECIMAL(10, 4) NOT NULL,
    is_bar_closed BOOLEAN NOT NULL,
    volume_history_size INT NOT NULL,
    volume_rate DECIMAL(20, 8),
    INDEX idx_symbol (symbol),
    INDEX idx_timestamp (timestamp),
    INDEX idx_symbol_timestamp (symbol, timestamp)
);

-- Insert default wallet for user ID 1
INSERT IGNORE INTO wallets (user_id, available_balance, position_value) 
VALUES (1, 1000000.00, 0.00);

-- Insert default session settings
INSERT IGNORE INTO session_settings (session_name, time_frame, trading_allowed, max_trades, position_size, reason) VALUES
('ASIAN', '00:00-08:00', FALSE, 0, '', '40% win rate drop'),
('LONDON', '08:00-13:00', TRUE, 25, '100%', ''),
('LONDON_NY', '13:00-17:00', TRUE, 35, '120%', ''),
('NEW_YORK', '17:00-21:00', TRUE, 20, '100%', ''),
('LATE_NY', '21:00-00:00', TRUE, 10, '80%', '');