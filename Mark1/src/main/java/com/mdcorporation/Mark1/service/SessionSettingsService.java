package com.mdcorporation.Mark1.service;

import com.mdcorporation.Mark1.entity.SessionSettings;
import com.mdcorporation.Mark1.repository.SessionSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
public class SessionSettingsService {
    
    @Autowired
    private SessionSettingsRepository sessionSettingsRepository;
    
    // Remove the circular dependency by not autowiring SessionManager
    // Instead, we'll update the session schedule through a different approach
    
    @PostConstruct
    public void initializeDefaultSettings() {
        // Check if settings already exist, if not, create default settings
        if (sessionSettingsRepository.count() == 0) {
            createDefaultSessionSettings();
        }
    }
    
    private void createDefaultSessionSettings() {
        // ASIAN Session
        SessionSettings asianSession = new SessionSettings(
            "ASIAN",
            "00:00-08:00",
            false,
            0,
            "",
            "40% win rate drop"
        );
        sessionSettingsRepository.save(asianSession);
        
        // LONDON Session
        SessionSettings londonSession = new SessionSettings(
            "LONDON",
            "08:00-13:00",
            true,
            25,
            "100%",
            ""
        );
        sessionSettingsRepository.save(londonSession);
        
        // LONDON_NY Session
        SessionSettings londonNySession = new SessionSettings(
            "LONDON_NY",
            "13:00-17:00",
            true,
            35,
            "120%",
            ""
        );
        sessionSettingsRepository.save(londonNySession);
        
        // NEW_YORK Session
        SessionSettings newYorkSession = new SessionSettings(
            "NEW_YORK",
            "17:00-21:00",
            true,
            20,
            "100%",
            ""
        );
        sessionSettingsRepository.save(newYorkSession);
        
        // LATE_NY Session
        SessionSettings lateNySession = new SessionSettings(
            "LATE_NY",
            "21:00-00:00",
            true,
            10,
            "80%",
            ""
        );
        sessionSettingsRepository.save(lateNySession);
        
        System.out.println("Default session settings initialized");
    }
    
    public List<SessionSettings> getAllSessionSettings() {
        return sessionSettingsRepository.findAll();
    }
    
    public Optional<SessionSettings> getSessionSettingsByName(String sessionName) {
        return sessionSettingsRepository.findBySessionName(sessionName);
    }
    
    public SessionSettings saveSessionSettings(SessionSettings sessionSettings) {
        return sessionSettingsRepository.save(sessionSettings);
    }
    
    public void updateSessionSettings(String sessionName, SessionSettings updatedSettings) {
        Optional<SessionSettings> existingSettings = sessionSettingsRepository.findBySessionName(sessionName);
        if (existingSettings.isPresent()) {
            SessionSettings settings = existingSettings.get();
            settings.setTimeFrame(updatedSettings.getTimeFrame());
            settings.setTradingAllowed(updatedSettings.isTradingAllowed());
            settings.setMaxTrades(updatedSettings.getMaxTrades());
            settings.setPositionSize(updatedSettings.getPositionSize());
            settings.setReason(updatedSettings.getReason());
            sessionSettingsRepository.save(settings);
        } else {
            updatedSettings.setSessionName(sessionName);
            sessionSettingsRepository.save(updatedSettings);
        }
    }
    
    public void deleteSessionSettings(Long id) {
        sessionSettingsRepository.deleteById(id);
    }
}