/**
 * Simple Trading Dashboard JavaScript
 * Handles communication with backend controllers and UI updates
 */

// Global state
let botState = {
    status: 'STOPPED',
    currentPrice: 0,
    priceChange: 0,
    availableBalance: 0,
    positionValue: 0,
    totalEquity: 0,
    totalTrades: 0,
    winRate: 0,
    totalPnl: 0,
    tradeHistory: [],
    // Indicator data
    ema12: [],
    ema26: [],
    macd: [],
    midPrices: [],
    rsi: [],
    bollingerBands: { upperBand: [], middleBand: [], lowerBand: [] },
    atr: [],
    vwap: [],
    roc: [],
    pricePositionInRange: [],
    // Volume data
    volumeHistory: [],
    currentVolumeRatio: null,
    // Candle data
    oneMinuteCandles: [],
    fifteenMinuteCandles: [],
    fourHourCandles: []
};

// DOM Elements
const elements = {
    // Bot Control
    cryptoSymbol: document.getElementById('crypto-symbol'),
    botStatus: document.getElementById('bot-status'),
    startBtn: document.getElementById('start-btn'),
    stopBtn: document.getElementById('stop-btn'),
    closeBtn: document.getElementById('close-btn'),
    
    // Market Data
    currentPrice: document.getElementById('current-price'),
    priceChange: document.getElementById('price-change'),
    lastUpdated: document.getElementById('last-updated'),
    
    // Manual Trading
    tradeSymbol: document.getElementById('trade-symbol'),
    tradeSide: document.getElementById('trade-side'),
    tradeQuantity: document.getElementById('trade-quantity'),
    tradePrice: document.getElementById('trade-price'),
    tradeStopPrice: document.getElementById('trade-stop-price'),
    tradeLeverage: document.getElementById('trade-leverage'),
    placeLimitOrderBtn: document.getElementById('place-limit-order-btn'),
    placeStopLossBtn: document.getElementById('place-stop-loss-btn'),
    placeTakeProfitBtn: document.getElementById('place-take-profit-btn'),
    setLeverageBtn: document.getElementById('set-leverage-btn'),
    tradeResult: document.getElementById('trade-result'),
    
    // Indicators
    ema12: document.getElementById('ema-12'),
    ema26: document.getElementById('ema-26'),
    macd: document.getElementById('macd'),
    rsi: document.getElementById('rsi'),
    atr: document.getElementById('atr'),
    roc: document.getElementById('roc'),
    vwap: document.getElementById('vwap'),
    bbWidth: document.getElementById('bb-width'),
    midPrices: document.getElementById('mid-prices'),
    volumeRatio: document.getElementById('volume-ratio'),
    
    // Wallet
    availableBalance: document.getElementById('available-balance'),
    positionValue: document.getElementById('position-value'),
    totalEquity: document.getElementById('total-equity'),
    depositBtn: document.getElementById('deposit-btn'),
    withdrawBtn: document.getElementById('withdraw-btn'),
    
    // Performance
    totalTrades: document.getElementById('total-trades'),
    winRate: document.getElementById('win-rate'),
    totalPnl: document.getElementById('total-pnl'),
    
    // Trade History
    tradeHistory: document.getElementById('trade-history'),
    
    // Candle Data
    oneMinuteCandles: document.getElementById('one-minute-candles'),
    fifteenMinuteCandles: document.getElementById('fifteen-minute-candles'),
    
    // Gemini AI
    geminiBtn: document.getElementById('gemini-btn'),
    geminiResult: document.getElementById('gemini-result'),
    decisionSignal: document.getElementById('decision-signal'),
    decisionReason: document.getElementById('decision-reason'),
    decisionPrediction: document.getElementById('decision-prediction'),
    decisionPrice: document.getElementById('decision-price'),
    decisionQuantity: document.getElementById('decision-quantity')
};

// Initialize when the page loads
document.addEventListener('DOMContentLoaded', function() {
    console.log('Dashboard loaded');
    setupEventListeners();
    
    // Set default symbol to ETH/USDT
    setCryptoSymbol('ethusdt');
    
    updateAllData();
    
    // Update data every 2 seconds
    setInterval(updateAllData, 2000);
    
    // Update candle data every 30 seconds
    setInterval(updateCandleData, 30000);
});

/**
 * Set up event listeners for UI controls
 */
function setupEventListeners() {
    // Bot Control
    elements.cryptoSymbol.addEventListener('change', function() {
        setCryptoSymbol(this.value);
    });
    
    elements.startBtn.addEventListener('click', startBot);
    elements.stopBtn.addEventListener('click', stopBot);
    elements.closeBtn.addEventListener('click', closePosition);
    
    // Wallet
    elements.depositBtn.addEventListener('click', showDepositModal);
    elements.withdrawBtn.addEventListener('click', showWithdrawModal);
    
    // Manual Trading
    elements.placeLimitOrderBtn.addEventListener('click', placeLimitOrder);
    elements.placeStopLossBtn.addEventListener('click', placeStopLossOrder);
    elements.placeTakeProfitBtn.addEventListener('click', placeTakeProfitOrder);
    elements.setLeverageBtn.addEventListener('click', setLeverage);
    
    // Gemini AI
    elements.geminiBtn.addEventListener('click', getGeminiDecision);
}

/**
 * Update all data from the backend
 */
function updateAllData() {
    updateBotState();
    updateWalletInfo();
    updatePerformanceMetrics();
    updateTradeHistory();
}

/**
 * Update candle data from the backend
 */
function updateCandleData() {
    updateCandleDisplay('1m', elements.oneMinuteCandles);
    updateCandleDisplay('15m', elements.fifteenMinuteCandles);
}

/**
 * Update bot state from the server
 */
function updateBotState() {
    fetch('/api/bot/state')
        .then(response => response.json())
        .then(data => {
            botState = {
                ...botState,
                ...data
            };
            updateBotDisplay();
            updateIndicatorDisplay();
        })
        .catch(error => {
            console.error('Error fetching bot state:', error);
        });
}

/**
 * Update bot display with current state
 */
function updateBotDisplay() {
    // Update bot status
    elements.botStatus.textContent = botState.status;
    elements.botStatus.className = 'status-indicator';
    
    if (botState.status === 'RUNNING') {
        elements.botStatus.classList.add('status-running');
        elements.startBtn.disabled = true;
        elements.stopBtn.disabled = false;
        elements.closeBtn.disabled = true;
    } else if (botState.status === 'POSITION_OPEN') {
        elements.botStatus.classList.add('status-position');
        elements.startBtn.disabled = true;
        elements.stopBtn.disabled = false;
        elements.closeBtn.disabled = false;
    } else {
        elements.botStatus.classList.add('status-stopped');
        elements.startBtn.disabled = false;
        elements.stopBtn.disabled = true;
        elements.closeBtn.disabled = true;
    }
    
    // Update market data
    elements.currentPrice.textContent = '$' + botState.currentPrice.toFixed(2);
    
    // Update price change with color coding
    const change = botState.priceChange || 0;
    elements.priceChange.textContent = change.toFixed(2) + '%';
    elements.priceChange.style.color = change >= 0 ? '#10b981' : '#ef4444';
    
    elements.lastUpdated.textContent = new Date().toLocaleTimeString();
}

/**
 * Update indicator display with current values
 */
function updateIndicatorDisplay() {
    // Display the latest EMA values
    if (botState.ema12 && botState.ema12.length > 0) {
        const latestEma12 = botState.ema12[botState.ema12.length - 1];
        elements.ema12.textContent = latestEma12.toFixed(2);
    } else {
        elements.ema12.textContent = '0.00';
    }
    
    if (botState.ema26 && botState.ema26.length > 0) {
        const latestEma26 = botState.ema26[botState.ema26.length - 1];
        elements.ema26.textContent = latestEma26.toFixed(2);
    } else {
        elements.ema26.textContent = '0.00';
    }
    
    // Display the latest MACD value
    if (botState.macd && botState.macd.length > 0) {
        const latestMacd = botState.macd[botState.macd.length - 1];
        elements.macd.textContent = latestMacd.toFixed(2);
        // Color coding for MACD
        elements.macd.style.color = latestMacd >= 0 ? '#10b981' : '#ef4444';
    } else {
        elements.macd.textContent = '0.00';
        elements.macd.style.color = '';
    }
    
    // Display RSI
    if (botState.rsi && botState.rsi.length > 0) {
        const latestRsi = botState.rsi[botState.rsi.length - 1];
        elements.rsi.textContent = latestRsi.toFixed(2);
        // Color coding for RSI (overbought/oversold)
        if (latestRsi > 70) {
            elements.rsi.style.color = '#ef4444'; // Overbought - red
        } else if (latestRsi < 30) {
            elements.rsi.style.color = '#10b981'; // Oversold - green
        } else {
            elements.rsi.style.color = ''; // Neutral
        }
    } else {
        elements.rsi.textContent = '0.00';
        elements.rsi.style.color = '';
    }
    
    // Display ATR
    if (botState.atr && botState.atr.length > 0) {
        const latestAtr = botState.atr[botState.atr.length - 1];
        elements.atr.textContent = latestAtr.toFixed(2);
    } else {
        elements.atr.textContent = '0.00';
    }
    
    // Display ROC
    if (botState.roc && botState.roc.length > 0) {
        const latestRoc = botState.roc[botState.roc.length - 1];
        elements.roc.textContent = latestRoc.toFixed(2);
        // Color coding for ROC
        elements.roc.style.color = latestRoc >= 0 ? '#10b981' : '#ef4444';
    } else {
        elements.roc.textContent = '0.00';
        elements.roc.style.color = '';
    }
    
    // Display VWAP
    if (botState.vwap && botState.vwap.length > 0) {
        const latestVwap = botState.vwap[botState.vwap.length - 1];
        elements.vwap.textContent = latestVwap.toFixed(2);
    } else {
        elements.vwap.textContent = '0.00';
    }
    
    // Display Bollinger Band Width
    if (botState.bollingerBands && 
        botState.bollingerBands.upperBand.length > 0 && 
        botState.bollingerBands.lowerBand.length > 0) {
        const latestUpper = botState.bollingerBands.upperBand[botState.bollingerBands.upperBand.length - 1];
        const latestLower = botState.bollingerBands.lowerBand[botState.bollingerBands.lowerBand.length - 1];
        const bbWidth = latestUpper - latestLower;
        elements.bbWidth.textContent = bbWidth.toFixed(2);
    } else {
        elements.bbWidth.textContent = '0.00';
    }
    
    // Display Volume Ratio
    if (botState.currentVolumeRatio !== null) {
        elements.volumeRatio.textContent = botState.currentVolumeRatio.toFixed(2);
        // Color coding for Volume Ratio (high volume = green, low volume = red)
        if (botState.currentVolumeRatio >= 1.5) {
            elements.volumeRatio.style.color = '#10b981'; // High volume - green
        } else if (botState.currentVolumeRatio < 1.0) {
            elements.volumeRatio.style.color = '#ef4444'; // Low volume - red
        } else {
            elements.volumeRatio.style.color = ''; // Normal volume
        }
    } else {
        elements.volumeRatio.textContent = '0.00';
        elements.volumeRatio.style.color = '';
    }
    
    // Display mid prices
    if (botState.midPrices && botState.midPrices.length > 0) {
        // Show last 3 mid prices
        const recentMidPrices = botState.midPrices.slice(-3);
        elements.midPrices.textContent = recentMidPrices.map(price => price.toFixed(2)).join(', ');
    } else {
        elements.midPrices.textContent = 'No data';
    }
}

/**
 * Update wallet information from the server
 */
function updateWalletInfo() {
    fetch('/api/wallet/info')
        .then(response => response.json())
        .then(data => {
            botState.availableBalance = data.availableBalance;
            botState.positionValue = data.positionValue;
            botState.totalEquity = data.totalEquity;
            updateWalletDisplay();
        })
        .catch(error => {
            console.error('Error fetching wallet info:', error);
        });
}

/**
 * Update wallet display with current data
 */
function updateWalletDisplay() {
    elements.availableBalance.textContent = '$' + parseFloat(botState.availableBalance).toFixed(2);
    elements.positionValue.textContent = '$' + parseFloat(botState.positionValue).toFixed(2);
    elements.totalEquity.textContent = '$' + parseFloat(botState.totalEquity).toFixed(2);
    
    // Color coding for position value
    if (parseFloat(botState.positionValue) > 0) {
        elements.positionValue.style.color = '#10b981';
    } else if (parseFloat(botState.positionValue) < 0) {
        elements.positionValue.style.color = '#ef4444';
    } else {
        elements.positionValue.style.color = '';
    }
}

/**
 * Update performance metrics from the server
 */
function updatePerformanceMetrics() {
    // Get total trades
    fetch('/api/wallet/trade-history/count')
        .then(response => response.json())
        .then(count => {
            botState.totalTrades = count;
            elements.totalTrades.textContent = count;
        })
        .catch(error => {
            console.error('Error fetching trade count:', error);
        });
    
    // Get win rate
    fetch('/api/wallet/trade-history/win-rate')
        .then(response => response.json())
        .then(winRate => {
            botState.winRate = winRate;
            elements.winRate.textContent = winRate.toFixed(2) + '%';
            elements.winRate.style.color = winRate >= 50 ? '#10b981' : '#ef4444';
        })
        .catch(error => {
            console.error('Error fetching win rate:', error);
        });
    
    // Get total P&L
    fetch('/api/wallet/trade-history/total-pnl')
        .then(response => response.json())
        .then(totalPnl => {
            botState.totalPnl = totalPnl || 0;
            elements.totalPnl.textContent = '$' + (totalPnl || 0).toFixed(2);
            elements.totalPnl.style.color = (totalPnl || 0) >= 0 ? '#10b981' : '#ef4444';
        })
        .catch(error => {
            console.error('Error fetching total P&L:', error);
        });
}

/**
 * Update trade history from the server
 */
function updateTradeHistory() {
    fetch('/api/wallet/trade-history')
        .then(response => response.json())
        .then(trades => {
            botState.tradeHistory = trades;
            updateTradeHistoryDisplay();
        })
        .catch(error => {
            console.error('Error fetching trade history:', error);
        });
}

/**
 * Update trade history display
 */
function updateTradeHistoryDisplay() {
    if (botState.tradeHistory.length === 0) {
        elements.tradeHistory.innerHTML = '<tr><td colspan="5" class="no-data">No trade history available</td></tr>';
        return;
    }
    
    // Show only the 10 most recent trades
    const recentTrades = botState.tradeHistory.slice(0, 10);
    elements.tradeHistory.innerHTML = '';
    
    recentTrades.forEach(trade => {
        const row = document.createElement('tr');
        
        // Format time
        const time = new Date(trade.timestamp).toLocaleTimeString();
        
        // Determine P&L color
        const pnlClass = trade.pnl >= 0 ? 'pnl-positive' : 'pnl-negative';
        
        row.innerHTML = `
            <td>${time}</td>
            <td>${trade.tradeType}</td>
            <td>$${trade.entryPrice ? trade.entryPrice.toFixed(2) : '0.00'}</td>
            <td>$${trade.exitPrice ? trade.exitPrice.toFixed(2) : '0.00'}</td>
            <td class="${pnlClass}">$${trade.pnl ? trade.pnl.toFixed(2) : '0.00'}</td>
        `;
        
        elements.tradeHistory.appendChild(row);
    });
}

/**
 * Update candle display for a specific timeframe
 */
function updateCandleDisplay(timeframe, element) {
    fetch(`/api/candles/${timeframe}`)
        .then(response => response.json())
        .then(candles => {
            if (candles.length === 0) {
                element.innerHTML = '<tr><td colspan="5" class="no-data">No candle data available</td></tr>';
                return;
            }
            
            element.innerHTML = '';
            
            // Display candles with numbers instead of timestamps (oldest first)
            candles.forEach((candle, index) => {
                const row = document.createElement('tr');
                
                // Number the candles from 1 (oldest) to N (newest)
                const candleNumber = index + 1;
                
                row.innerHTML = `
                    <td>${candleNumber}</td>
                    <td>${parseFloat(candle.open).toFixed(2)}</td>
                    <td>${parseFloat(candle.high).toFixed(2)}</td>
                    <td>${parseFloat(candle.low).toFixed(2)}</td>
                    <td>${parseFloat(candle.close).toFixed(2)}</td>
                `;
                
                element.appendChild(row);
            });
        })
        .catch(error => {
            console.error(`Error fetching ${timeframe} candles:`, error);
            element.innerHTML = '<tr><td colspan="5" class="no-data">Error loading data</td></tr>';
        });
}

/**
 * Set the cryptocurrency symbol to monitor
 */
function setCryptoSymbol(symbol) {
    fetch(`/api/crypto/symbol?symbol=${symbol}`, {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log('Symbol set:', data);
        showMessage('Monitoring ' + symbol.toUpperCase(), 'success');
        updateAllData();
        // Update candle data immediately when symbol changes
        setTimeout(updateCandleData, 1000);
    })
    .catch(error => {
        console.error('Error setting cryptocurrency symbol:', error);
        showMessage('Error setting symbol', 'error');
    });
}

/**
 * Start the bot
 */
function startBot() {
    fetch('/api/bot/start', {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log(data);
        showMessage('Bot started successfully', 'success');
        updateAllData();
    })
    .catch(error => {
        console.error('Error starting bot:', error);
        showMessage('Error starting bot', 'error');
    });
}

/**
 * Stop the bot
 */
function stopBot() {
    fetch('/api/bot/stop', {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log(data);
        showMessage('Bot stopped successfully', 'info');
        updateAllData();
    })
    .catch(error => {
        console.error('Error stopping bot:', error);
        showMessage('Error stopping bot', 'error');
    });
}

/**
 * Close the current position
 */
function closePosition() {
    fetch('/api/bot/close', {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log(data);
        showMessage('Position closed successfully', 'info');
        updateAllData();
    })
    .catch(error => {
        console.error('Error closing position:', error);
        showMessage('Error closing position', 'error');
    });
}

/**
 * Show deposit modal
 */
function showDepositModal() {
    const amount = prompt('Enter deposit amount:');
    if (amount && !isNaN(amount) && parseFloat(amount) > 0) {
        depositFunds(parseFloat(amount));
    } else if (amount !== null) {
        showMessage('Please enter a valid amount', 'warning');
    }
}

/**
 * Show withdraw modal
 */
function showWithdrawModal() {
    const amount = prompt('Enter withdrawal amount:');
    if (amount && !isNaN(amount) && parseFloat(amount) > 0) {
        withdrawFunds(parseFloat(amount));
    } else if (amount !== null) {
        showMessage('Please enter a valid amount', 'warning');
    }
}

/**
 * Deposit funds to wallet
 */
function depositFunds(amount) {
    fetch(`/api/wallet/deposit?amount=${amount}`, {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log('Deposit response:', data);
        showMessage(data, 'success');
        updateWalletInfo();
    })
    .catch(error => {
        console.error('Error depositing funds:', error);
        showMessage('Error depositing funds', 'error');
    });
}

/**
 * Withdraw funds from wallet
 */
function withdrawFunds(amount) {
    fetch(`/api/wallet/withdraw?amount=${amount}`, {
        method: 'POST'
    })
    .then(response => response.text())
    .then(data => {
        console.log('Withdraw response:', data);
        showMessage(data, 'info');
        updateWalletInfo();
    })
    .catch(error => {
        console.error('Error withdrawing funds:', error);
        showMessage('Error withdrawing funds', 'error');
    });
}

/**
 * Place a limit order
 */
function placeLimitOrder() {
    const symbol = elements.tradeSymbol.value;
    const side = elements.tradeSide.value;
    const quantity = parseFloat(elements.tradeQuantity.value);
    const price = parseFloat(elements.tradePrice.value);
    
    if (!symbol || isNaN(quantity) || isNaN(price)) {
        showMessage('Please fill in all required fields for limit order', 'error');
        return;
    }
    
    const orderData = {
        symbol: symbol,
        side: side,
        quantity: quantity,
        price: price
    };
    
    // Disable button during request
    elements.placeLimitOrderBtn.disabled = true;
    elements.placeLimitOrderBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Placing Order...';
    
    fetch('/api/trade/limit', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(orderData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showMessage('Limit order placed successfully', 'success');
            showTradeResult(data, 'success');
        } else {
            showMessage('Error placing limit order: ' + data.message, 'error');
            showTradeResult(data, 'error');
        }
    })
    .catch(error => {
        console.error('Error placing limit order:', error);
        showMessage('Error placing limit order: ' + error.message, 'error');
        showTradeResult({message: error.message}, 'error');
    })
    .finally(() => {
        // Re-enable button
        elements.placeLimitOrderBtn.disabled = false;
        elements.placeLimitOrderBtn.innerHTML = '<i class="fas fa-shopping-cart"></i> Place Limit Order';
    });
}

/**
 * Place a stop loss order
 */
function placeStopLossOrder() {
    const symbol = elements.tradeSymbol.value;
    const side = elements.tradeSide.value;
    const stopPrice = parseFloat(elements.tradeStopPrice.value);
    
    if (!symbol || isNaN(stopPrice)) {
        showMessage('Please fill in all required fields for stop loss order', 'error');
        return;
    }
    
    const orderData = {
        symbol: symbol,
        side: side,
        stopPrice: stopPrice
    };
    
    // Disable button during request
    elements.placeStopLossBtn.disabled = true;
    elements.placeStopLossBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Placing Order...';
    
    fetch('/api/trade/stop-loss', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(orderData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showMessage('Stop loss order placed successfully', 'success');
            showTradeResult(data, 'success');
        } else {
            showMessage('Error placing stop loss order: ' + data.message, 'error');
            showTradeResult(data, 'error');
        }
    })
    .catch(error => {
        console.error('Error placing stop loss order:', error);
        showMessage('Error placing stop loss order: ' + error.message, 'error');
        showTradeResult({message: error.message}, 'error');
    })
    .finally(() => {
        // Re-enable button
        elements.placeStopLossBtn.disabled = false;
        elements.placeStopLossBtn.innerHTML = '<i class="fas fa-stop-circle"></i> Place Stop Loss';
    });
}

/**
 * Place a take profit order
 */
function placeTakeProfitOrder() {
    const symbol = elements.tradeSymbol.value;
    const side = elements.tradeSide.value;
    const takeProfitPrice = parseFloat(elements.tradeStopPrice.value);
    
    if (!symbol || isNaN(takeProfitPrice)) {
        showMessage('Please fill in all required fields for take profit order', 'error');
        return;
    }
    
    const orderData = {
        symbol: symbol,
        side: side,
        takeProfitPrice: takeProfitPrice
    };
    
    // Disable button during request
    elements.placeTakeProfitBtn.disabled = true;
    elements.placeTakeProfitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Placing Order...';
    
    fetch('/api/trade/take-profit', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(orderData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showMessage('Take profit order placed successfully', 'success');
            showTradeResult(data, 'success');
        } else {
            showMessage('Error placing take profit order: ' + data.message, 'error');
            showTradeResult(data, 'error');
        }
    })
    .catch(error => {
        console.error('Error placing take profit order:', error);
        showMessage('Error placing take profit order: ' + error.message, 'error');
        showTradeResult({message: error.message}, 'error');
    })
    .finally(() => {
        // Re-enable button
        elements.placeTakeProfitBtn.disabled = false;
        elements.placeTakeProfitBtn.innerHTML = '<i class="fas fa-bullseye"></i> Place Take Profit';
    });
}

/**
 * Set leverage for a symbol
 */
function setLeverage() {
    const symbol = elements.tradeSymbol.value;
    const leverage = parseInt(elements.tradeLeverage.value);
    
    if (!symbol || isNaN(leverage)) {
        showMessage('Please fill in all required fields for leverage', 'error');
        return;
    }
    
    const leverageData = {
        symbol: symbol,
        leverage: leverage
    };
    
    // Disable button during request
    elements.setLeverageBtn.disabled = true;
    elements.setLeverageBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Setting Leverage...';
    
    fetch('/api/trade/leverage', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(leverageData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showMessage('Leverage set successfully', 'success');
            showTradeResult(data, 'success');
        } else {
            showMessage('Error setting leverage: ' + data.message, 'error');
            showTradeResult(data, 'error');
        }
    })
    .catch(error => {
        console.error('Error setting leverage:', error);
        showMessage('Error setting leverage: ' + error.message, 'error');
        showTradeResult({message: error.message}, 'error');
    })
    .finally(() => {
        // Re-enable button
        elements.setLeverageBtn.disabled = false;
        elements.setLeverageBtn.innerHTML = '<i class="fas fa-cog"></i> Set Leverage';
    });
}

/**
 * Show trade result in the UI
 */
function showTradeResult(data, type) {
    if (elements.tradeResult) {
        elements.tradeResult.style.display = 'block';
        elements.tradeResult.className = 'alert';
        elements.tradeResult.classList.add(type === 'success' ? 'alert-success' : 'alert-danger');
        elements.tradeResult.textContent = data.message || 'Operation completed';
        
        // Hide after 5 seconds
        setTimeout(() => {
            elements.tradeResult.style.display = 'none';
        }, 5000);
    }
}

/**
 * Get trading decision from Gemini AI
 */
function getGeminiDecision() {
    // Show loading state
    elements.geminiBtn.disabled = true;
    elements.geminiBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Analyzing...';
    
    fetch('/api/gemini/decision', {
        method: 'POST'
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Server returned ' + response.status + ': ' + response.statusText);
        }
        return response.json();
    })
    .then(decision => {
        // Show the result section
        elements.geminiResult.classList.remove('hidden');
        
        // Update the decision display
        elements.decisionSignal.textContent = decision.signal || '-';
        elements.decisionSignal.className = 'decision-value';
        
        // Add signal-specific styling
        if (decision.signal) {
            const signal = decision.signal.toLowerCase();
            if (signal === 'buy') {
                elements.decisionSignal.classList.add('signal-buy');
            } else if (signal === 'sell') {
                elements.decisionSignal.classList.add('signal-sell');
            } else if (signal === 'wait') {
                elements.decisionSignal.classList.add('signal-wait');
            } else if (signal === 'error') {
                elements.decisionSignal.classList.add('signal-error');
            }
        }
        
        elements.decisionReason.textContent = decision.reason || '-';
        elements.decisionPrediction.textContent = decision.prediction_105 || '-';
        elements.decisionPrice.textContent = decision.price || '-';
        elements.decisionQuantity.textContent = decision.quantity || '-';
        
        // Scroll to the result
        elements.geminiResult.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    })
    .catch(error => {
        console.error('Error getting Gemini decision:', error);
        showMessage('Error getting AI decision: ' + error.message, 'error');
        
        // Show error in the result section
        elements.geminiResult.classList.remove('hidden');
        elements.decisionSignal.textContent = 'ERROR';
        elements.decisionSignal.className = 'decision-value signal-error';
        elements.decisionReason.textContent = error.message;
        elements.decisionPrediction.textContent = '-';
        elements.decisionPrice.textContent = '-';
        elements.decisionQuantity.textContent = '-';
    })
    .finally(() => {
        // Reset button state
        elements.geminiBtn.disabled = false;
        elements.geminiBtn.innerHTML = '<i class="fas fa-robot"></i> Get AI Decision';
    });
}

/**
 * Display a message to the user
 */
function showMessage(message, type = 'info') {
    // Remove any existing messages
    const existingMessage = document.querySelector('.message');
    if (existingMessage) {
        existingMessage.remove();
    }
    
    // Create new message
    const messageEl = document.createElement('div');
    messageEl.className = `message ${type}`;
    messageEl.textContent = message;
    
    // Add to document
    document.body.appendChild(messageEl);
    
    // Remove after 3 seconds
    setTimeout(() => {
        if (messageEl.parentNode) {
            messageEl.parentNode.removeChild(messageEl);
        }
    }, 3000);
}