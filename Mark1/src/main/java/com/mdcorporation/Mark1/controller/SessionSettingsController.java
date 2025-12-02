package com.mdcorporation.Mark1.controller;

import com.mdcorporation.Mark1.entity.SessionSettings;
import com.mdcorporation.Mark1.service.SessionSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/api/session-settings")
public class SessionSettingsController {
    
    @Autowired
    private SessionSettingsService sessionSettingsService;
    
    @GetMapping
    @ResponseBody
    public List<SessionSettings> getAllSessionSettings() {
        return sessionSettingsService.getAllSessionSettings();
    }
    
    @GetMapping("/{sessionName}")
    @ResponseBody
    public ResponseEntity<SessionSettings> getSessionSettingsByName(@PathVariable String sessionName) {
        Optional<SessionSettings> settings = sessionSettingsService.getSessionSettingsByName(sessionName);
        if (settings.isPresent()) {
            return ResponseEntity.ok(settings.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping
    @ResponseBody
    public SessionSettings createSessionSettings(@RequestBody SessionSettings sessionSettings) {
        return sessionSettingsService.saveSessionSettings(sessionSettings);
    }
    
    @PutMapping("/{sessionName}")
    @ResponseBody
    public ResponseEntity<SessionSettings> updateSessionSettings(@PathVariable String sessionName, @RequestBody SessionSettings updatedSettings) {
        Optional<SessionSettings> existingSettings = sessionSettingsService.getSessionSettingsByName(sessionName);
        if (existingSettings.isPresent()) {
            sessionSettingsService.updateSessionSettings(sessionName, updatedSettings);
            Optional<SessionSettings> updated = sessionSettingsService.getSessionSettingsByName(sessionName);
            return ResponseEntity.ok(updated.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteSessionSettings(@PathVariable Long id) {
        sessionSettingsService.deleteSessionSettings(id);
        return ResponseEntity.ok("Session settings deleted successfully");
    }
}