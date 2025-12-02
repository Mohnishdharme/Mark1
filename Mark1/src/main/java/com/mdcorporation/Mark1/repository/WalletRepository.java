package com.mdcorporation.Mark1.repository;

import com.mdcorporation.Mark1.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    
    Optional<Wallet> findByUserId(Long userId);
    
    @Modifying
    @Query("UPDATE Wallet w SET w.availableBalance = w.availableBalance + :amount WHERE w.userId = :userId")
    int depositToWallet(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    @Modifying
    @Query("UPDATE Wallet w SET w.availableBalance = w.availableBalance - :amount WHERE w.userId = :userId AND w.availableBalance >= :amount")
    int withdrawFromWallet(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    @Modifying
    @Query("UPDATE Wallet w SET w.positionValue = :positionValue WHERE w.userId = :userId")
    int updatePositionValue(@Param("userId") Long userId, @Param("positionValue") BigDecimal positionValue);
}