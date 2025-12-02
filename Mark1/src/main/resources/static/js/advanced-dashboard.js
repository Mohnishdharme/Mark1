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

// Load session settings module if it exists
document.addEventListener('DOMContentLoaded', function() {
    // Check if we're on the advanced dashboard page
    if (document.getElementById('session-settings-container')) {
        // Dynamically load the session settings script
        const script = document.createElement('script');
        script.src = 'js/session-settings.js';
        script.onload = function() {
            console.log('Session settings module loaded');
        };
        script.onerror = function() {
            console.log('Session settings module not available');
        };
        document.head.appendChild(script);
    }
});