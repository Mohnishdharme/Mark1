package com.mdcorporation.Mark1.repository;

import com.mdcorporation.Mark1.entity.TradeHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TradeHistoryRepository extends JpaRepository<TradeHistory, Long> {
    
    List<TradeHistory> findByUserIdOrderByTimestampDesc(Long userId);
    
    @Query("SELECT t FROM TradeHistory t WHERE t.userId = :userId ORDER BY t.timestamp DESC")
    List<TradeHistory> findRecentTrades(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM TradeHistory t WHERE t.userId = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT SUM(t.pnl) FROM TradeHistory t WHERE t.userId = :userId")
    Double sumPnlByUserId(@Param("userId") Long userId);
}