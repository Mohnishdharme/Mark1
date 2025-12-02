package com.mdcorporation.Mark1.service;

import com.mdcorporation.Mark1.entity.SessionSettings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SessionManager {
    
    @Autowired
    private SessionSettingsService sessionSettingsService;
    
    private final Map<String, String> sessionSchedule;
    private final Map<String, Integer> sessionTradeCounters;
    
    public SessionManager() {
        // Initialize session schedule with default values
        sessionSchedule = new HashMap<>();
        sessionSchedule.put("00:00-08:00", "ASIAN");      // OFF
        sessionSchedule.put("08:00-13:00", "LONDON");     // HIGH ACTIVITY  
        sessionSchedule.put("13:00-17:00", "LONDON_NY");  // MAX ACTIVITY
        sessionSchedule.put("17:00-21:00", "NEW_YORK");   // MEDIUM ACTIVITY
        sessionSchedule.put("21:00-00:00", "LATE_NY");    // LOW ACTIVITY
        
        // Initialize trade counters for each session
        sessionTradeCounters = new HashMap<>();
    }
    
    @PostConstruct
    public void initializeTradeCounters() {
        // Initialize trade counters with all session names
        List<SessionSettings> allSettings = sessionSettingsService.getAllSessionSettings();
        for (SessionSettings settings : allSettings) {
            sessionTradeCounters.put(settings.getSessionName(), 0);
            // Update the session schedule with the time frame from database
            updateSessionSchedule(settings.getSessionName(), settings.getTimeFrame());
        }
        
        // Also ensure our default sessions are in the map
        sessionTradeCounters.put("ASIAN", 0);
        sessionTradeCounters.put("LONDON", 0);
        sessionTradeCounters.put("LONDON_NY", 0);
        sessionTradeCounters.put("NEW_YORK", 0);
        sessionTradeCounters.put("LATE_NY", 0);
    }
    
    /**
     * Determines if trading is allowed at the current time based on session rules
     * @param currentTime The current time to check
     * @return true if trading is allowed, false otherwise
     */
    public boolean shouldTrade(LocalTime currentTime) {
        String session = getCurrentSession(currentTime);
        SessionRules sessionRules = getSessionRules(session);
        
        return sessionRules.tradingAllowed && 
               getTradesThisSession(session) < sessionRules.maxTrades;
    }
    
    /**
     * Gets the current trading session based on time
     * @param currentTime The current time
     * @return The session name (e.g., "LONDON", "NEW_YORK")
     */
    public String getCurrentSession(LocalTime currentTime) {
        for (Map.Entry<String, String> entry : sessionSchedule.entrySet()) {
            String timeRange = entry.getKey();
            String session = entry.getValue();
            
            // Parse the time range
            String[] times = timeRange.split("-");
            if (times.length != 2) {
                continue; // Invalid time range format
            }
            
            try {
                LocalTime startTime = LocalTime.parse(times[0].trim());
                LocalTime endTime = LocalTime.parse(times[1].trim());
                
                // Handle overnight sessions (e.g., 21:00-00:00)
                if (startTime.isAfter(endTime)) {
                    if (currentTime.isAfter(startTime) || currentTime.isBefore(endTime)) {
                        return session;
                    }
                } else {
                    if (!currentTime.isBefore(startTime) && currentTime.isBefore(endTime)) {
                        return session;
                    }
                }
            } catch (Exception e) {
                // Invalid time format, skip this entry
                System.err.println("Invalid time format in session schedule: " + timeRange);
                continue;
            }
        }
        return "UNKNOWN"; // Default case
    }
    
    /**
     * Gets the rules for a specific session
     * @param session The session name
     * @return The session rules
     */
    public SessionRules getSessionRules(String session) {
        // Get settings from database
        java.util.Optional<SessionSettings> settingsOpt = sessionSettingsService.getSessionSettingsByName(session);
        if (settingsOpt.isPresent()) {
            SessionSettings settings = settingsOpt.get();
            return new SessionRules(
                settings.isTradingAllowed(),
                settings.getMaxTrades(),
                settings.getPositionSize(),
                settings.getReason()
            );
        }
        
        // Fallback to default values
        switch (session) {
            case "ASIAN":
                return new SessionRules(false, 0, "", "40% win rate drop");
            case "LONDON":
                return new SessionRules(true, 25, "100%");
            case "LONDON_NY":
                return new SessionRules(true, 35, "120%");
            case "NEW_YORK":
                return new SessionRules(true, 20, "100%");
            case "LATE_NY":
                return new SessionRules(true, 10, "80%");
            default:
                return new SessionRules(false, 0, "", "Unknown session");
        }
    }
    
    /**
     * Gets the number of trades executed in the specified session
     * @param session The session name
     * @return The number of trades
     */
    public int getTradesThisSession(String session) {
        return sessionTradeCounters.getOrDefault(session, 0);
    }
    
    /**
     * Increments the trade counter for the specified session
     * @param session The session name
     */
    public void incrementTradesForSession(String session) {
        sessionTradeCounters.put(session, getTradesThisSession(session) + 1);
    }
    
    /**
     * Resets the trade counter for all sessions (to be called at session boundaries)
     */
    public void resetTradeCounters() {
        for (String session : sessionTradeCounters.keySet()) {
            sessionTradeCounters.put(session, 0);
        }
    }
    
    /**
     * Gets all session settings from the database
     * @return List of all session settings
     */
    public List<SessionSettings> getAllSessionSettings() {
        return sessionSettingsService.getAllSessionSettings();
    }
    
    /**
     * Updates the session schedule with new time frames
     * @param session The session name
     * @param timeFrame The new time frame (e.g., "08:00-13:00")
     */
    public void updateSessionSchedule(String session, String timeFrame) {
        // Validate time frame format
        if (timeFrame == null || timeFrame.trim().isEmpty()) {
            System.err.println("Invalid time frame provided for session " + session);
            return;
        }
        
        String[] times = timeFrame.split("-");
        if (times.length != 2) {
            System.err.println("Invalid time frame format for session " + session + ": " + timeFrame);
            return;
        }
        
        try {
            // Validate time format
            LocalTime.parse(times[0].trim());
            LocalTime.parse(times[1].trim());
        } catch (Exception e) {
            System.err.println("Invalid time format in time frame for session " + session + ": " + timeFrame);
            return;
        }
        
        // Find the old time frame for this session and remove it
        String oldTimeFrame = null;
        for (Map.Entry<String, String> entry : sessionSchedule.entrySet()) {
            if (session.equals(entry.getValue())) {
                oldTimeFrame = entry.getKey();
                break;
            }
        }
        
        if (oldTimeFrame != null) {
            sessionSchedule.remove(oldTimeFrame);
        }
        
        // Add the new time frame
        sessionSchedule.put(timeFrame.trim(), session);
    }
    
    /**
     * Inner class representing session rules
     */
    public static class SessionRules {
        public final boolean tradingAllowed;
        public final int maxTrades;
        public final String positionSize;
        public final String reason;
        
        public SessionRules(boolean tradingAllowed, int maxTrades, String positionSize) {
            this.tradingAllowed = tradingAllowed;
            this.maxTrades = maxTrades;
            this.positionSize = positionSize;
            this.reason = "";
        }
        
        public SessionRules(boolean tradingAllowed, int maxTrades, String positionSize, String reason) {
            this.tradingAllowed = tradingAllowed;
            this.maxTrades = maxTrades;
            this.positionSize = positionSize;
            this.reason = reason;
        }
    }
}