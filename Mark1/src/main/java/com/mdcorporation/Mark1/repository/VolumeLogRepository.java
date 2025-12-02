package com.mdcorporation.Mark1.repository;

import com.mdcorporation.Mark1.entity.VolumeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VolumeLogRepository extends JpaRepository<VolumeLog, Long> {
    List<VolumeLog> findBySymbolOrderByTimestampDesc(String symbol);
    List<VolumeLog> findBySymbolAndTimestampBetween(String symbol, LocalDateTime start, LocalDateTime end);
    List<VolumeLog> findTop100BySymbolOrderByTimestampDesc(String symbol);
}
