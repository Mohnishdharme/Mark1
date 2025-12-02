package com.mdcorporation.Mark1.repository;

import com.mdcorporation.Mark1.entity.SessionSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SessionSettingsRepository extends JpaRepository<SessionSettings, Long> {
    
    Optional<SessionSettings> findBySessionName(String sessionName);
    
    boolean existsBySessionName(String sessionName);
}