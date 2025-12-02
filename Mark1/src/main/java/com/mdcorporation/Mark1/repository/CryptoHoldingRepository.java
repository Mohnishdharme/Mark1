package com.mdcorporation.Mark1.repository;

import com.mdcorporation.Mark1.entity.CryptoHolding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CryptoHoldingRepository extends JpaRepository<CryptoHolding, Long> {
    
    List<CryptoHolding> findByWalletId(Long walletId);
    
    Optional<CryptoHolding> findByWalletIdAndSymbol(Long walletId, String symbol);
    
    @Modifying
    @Query("UPDATE CryptoHolding c SET c.amount = c.amount + :amount WHERE c.walletId = :walletId AND c.symbol = :symbol")
    int updateHoldingAmount(@Param("walletId") Long walletId, @Param("symbol") String symbol, @Param("amount") BigDecimal amount);
    
    @Modifying
    @Query("DELETE FROM CryptoHolding c WHERE c.walletId = :walletId AND c.symbol = :symbol AND c.amount = 0")
    int deleteEmptyHolding(@Param("walletId") Long walletId, @Param("symbol") String symbol);
}