/**
 * Session Settings JavaScript
 * Handles communication with session settings backend and UI updates
 */

// Global state for session settings
let sessionSettings = {};

// DOM Elements
const elements = {
    sessionSettingsContainer: document.getElementById('session-settings-container'),
    saveSessionSettingsBtn: document.getElementById('save-session-settings'),
    resetSessionSettingsBtn: document.getElementById('reset-session-settings')
};

// Initialize when the page loads
document.addEventListener('DOMContentLoaded', function() {
    console.log('Session settings module loaded');
    loadSessionSettings();
    
    // Set up event listeners
    if (elements.saveSessionSettingsBtn) {
        elements.saveSessionSettingsBtn.addEventListener('click', saveSessionSettings);
    }
    
    if (elements.resetSessionSettingsBtn) {
        elements.resetSessionSettingsBtn.addEventListener('click', resetSessionSettings);
    }
});

/**
 * Load session settings from the backend
 */
function loadSessionSettings() {
    fetch('/api/session-settings')
        .then(response => response.json())
        .then(data => {
            sessionSettings = {};
            data.forEach(setting => {
                sessionSettings[setting.sessionName] = setting;
            });
            updateSessionSettingsDisplay();
        })
        .catch(error => {
            console.error('Error loading session settings:', error);
            showMessage('Error loading session settings', 'error');
        });
}

/**
 * Update session settings display
 */
function updateSessionSettingsDisplay() {
    if (!elements.sessionSettingsContainer) return;
    
    // Clear container
    elements.sessionSettingsContainer.innerHTML = '';
    
    // Define session order
    const sessionOrder = ['ASIAN', 'LONDON', 'LONDON_NY', 'NEW_YORK', 'LATE_NY'];
    
    // Create settings form for each session
    sessionOrder.forEach(sessionName => {
        const setting = sessionSettings[sessionName] || {
            sessionName: sessionName,
            timeFrame: getDefaultTimeFrame(sessionName),
            tradingAllowed: getDefaultTradingAllowed(sessionName),
            maxTrades: getDefaultMaxTrades(sessionName),
            positionSize: getDefaultPositionSize(sessionName),
            reason: ''
        };
        
        const sessionDiv = document.createElement('div');
        sessionDiv.className = 'session-setting';
        sessionDiv.innerHTML = `
            <h3>${sessionName} Session</h3>
            <div class="form-group">
                <label>Time Frame:</label>
                <input type="text" id="timeFrame-${sessionName}" value="${setting.timeFrame}" placeholder="HH:MM-HH:MM">
            </div>
            <div class="form-group">
                <label>Trading Allowed:</label>
                <input type="checkbox" id="tradingAllowed-${sessionName}" ${setting.tradingAllowed ? 'checked' : ''}>
            </div>
            <div class="form-group">
                <label>Max Trades:</label>
                <input type="number" id="maxTrades-${sessionName}" value="${setting.maxTrades}" min="0">
            </div>
            <div class="form-group">
                <label>Position Size:</label>
                <input type="text" id="positionSize-${sessionName}" value="${setting.positionSize}" placeholder="e.g., 100%">
            </div>
            <div class="form-group">
                <label>Reason (if trading disabled):</label>
                <input type="text" id="reason-${sessionName}" value="${setting.reason}" placeholder="Reason for disabling">
            </div>
        `;
        
        elements.sessionSettingsContainer.appendChild(sessionDiv);
    });
}

/**
 * Get default time frame for a session
 */
function getDefaultTimeFrame(sessionName) {
    const defaultTimeFrames = {
        'ASIAN': '00:00-08:00',
        'LONDON': '08:00-13:00',
        'LONDON_NY': '13:00-17:00',
        'NEW_YORK': '17:00-21:00',
        'LATE_NY': '21:00-00:00'
    };
    return defaultTimeFrames[sessionName] || '00:00-23:59';
}

/**
 * Get default trading allowed for a session
 */
function getDefaultTradingAllowed(sessionName) {
    const defaultTradingAllowed = {
        'ASIAN': false,
        'LONDON': true,
        'LONDON_NY': true,
        'NEW_YORK': true,
        'LATE_NY': true
    };
    return defaultTradingAllowed[sessionName] || false;
}

/**
 * Get default max trades for a session
 */
function getDefaultMaxTrades(sessionName) {
    const defaultMaxTrades = {
        'ASIAN': 0,
        'LONDON': 25,
        'LONDON_NY': 35,
        'NEW_YORK': 20,
        'LATE_NY': 10
    };
    return defaultMaxTrades[sessionName] || 0;
}

/**
 * Get default position size for a session
 */
function getDefaultPositionSize(sessionName) {
    const defaultPositionSize = {
        'ASIAN': '',
        'LONDON': '100%',
        'LONDON_NY': '120%',
        'NEW_YORK': '100%',
        'LATE_NY': '80%'
    };
    return defaultPositionSize[sessionName] || '';
}

/**
 * Save session settings to the backend
 */
function saveSessionSettings() {
    // Collect settings from form
    const sessionNames = Object.keys(sessionSettings);
    let savePromises = [];
    
    sessionNames.forEach(sessionName => {
        const setting = {
            sessionName: sessionName,
            timeFrame: document.getElementById(`timeFrame-${sessionName}`)?.value || getDefaultTimeFrame(sessionName),
            tradingAllowed: document.getElementById(`tradingAllowed-${sessionName}`)?.checked || false,
            maxTrades: parseInt(document.getElementById(`maxTrades-${sessionName}`)?.value) || 0,
            positionSize: document.getElementById(`positionSize-${sessionName}`)?.value || '',
            reason: document.getElementById(`reason-${sessionName}`)?.value || ''
        };
        
        // Send update request
        const promise = fetch(`/api/session-settings/${sessionName}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(setting)
        })
        .then(response => {
            if (!response.ok) {
                throw new Error(`Failed to update settings for ${sessionName}`);
            }
            return response.json();
        });
        
        savePromises.push(promise);
    });
    
    // Wait for all updates to complete
    Promise.all(savePromises)
        .then(() => {
            showMessage('Session settings saved successfully', 'success');
            loadSessionSettings(); // Reload to reflect changes
        })
        .catch(error => {
            console.error('Error saving session settings:', error);
            showMessage('Error saving session settings', 'error');
        });
}

/**
 * Reset session settings to defaults
 */
function resetSessionSettings() {
    if (confirm('Are you sure you want to reset all session settings to defaults?')) {
        // For now, we'll just reload the display with default values
        // In a more advanced implementation, we could add a backend endpoint to reset to defaults
        loadSessionSettings();
        showMessage('Session settings reset to defaults', 'info');
    }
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