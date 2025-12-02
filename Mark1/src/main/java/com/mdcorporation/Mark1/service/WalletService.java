package com.mdcorporation.Mark1.service;

import com.mdcorporation.Mark1.entity.Wallet;
import com.mdcorporation.Mark1.entity.CryptoHolding;
import com.mdcorporation.Mark1.repository.WalletRepository;
import com.mdcorporation.Mark1.repository.CryptoHoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class WalletService {
    
    @Autowired
    private WalletRepository walletRepository;
    
    @Autowired
    private CryptoHoldingRepository cryptoHoldingRepository;
    
    // In-memory fallback for when database is not available
    private volatile Wallet inMemoryWallet = null;
    private final Map<String, BigDecimal> inMemoryHoldings = new ConcurrentHashMap<>();
    
    // Default user ID for demo purposes
    private static final Long DEFAULT_USER_ID = 1L;
    
    // Higher initial balance for testing - increased from 100,000 to 1,000,000
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("1000000.00");
    
    // Wallet information class
    public static class WalletInfo {
        public BigDecimal availableBalance;
        public BigDecimal positionValue;
        public BigDecimal totalEquity;
        public Map<String, BigDecimal> cryptoHoldings;
        
        public WalletInfo(BigDecimal availableBalance, BigDecimal positionValue, BigDecimal totalEquity, Map<String, BigDecimal> cryptoHoldings) {
            this.availableBalance = availableBalance;
            this.positionValue = positionValue;
            this.totalEquity = totalEquity;
            this.cryptoHoldings = cryptoHoldings;
        }
    }
    
    /**
     * Initialize wallet for default user if it doesn't exist
     */
    @Transactional
    public void initializeWallet() {
        try {
            if (!walletRepository.findByUserId(DEFAULT_USER_ID).isPresent()) {
                Wallet wallet = new Wallet();
                wallet.setUserId(DEFAULT_USER_ID);
                wallet.setAvailableBalance(INITIAL_BALANCE);
                wallet.setPositionValue(BigDecimal.ZERO);
                walletRepository.save(wallet);
                
                // Initialize with some default holdings
                String[] symbols = {"BTC", "ETH", "BNB", "ADA", "SOL"};
                for (String symbol : symbols) {
                    CryptoHolding holding = new CryptoHolding();
                    holding.setWalletId(wallet.getId());
                    holding.setSymbol(symbol);
                    holding.setAmount(BigDecimal.ZERO);
                    cryptoHoldingRepository.save(holding);
                }
                
                System.out.println("Wallet initialized with balance: $" + INITIAL_BALANCE);
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize database wallet: " + e.getMessage());
            e.printStackTrace();
            // Initialize in-memory wallet as fallback
            initializeInMemoryWallet();
        }
    }
    
    /**
     * Initialize in-memory wallet as fallback
     */
    private void initializeInMemoryWallet() {
        if (inMemoryWallet == null) {
            inMemoryWallet = new Wallet();
            inMemoryWallet.setId(1L);
            inMemoryWallet.setUserId(DEFAULT_USER_ID);
            inMemoryWallet.setAvailableBalance(INITIAL_BALANCE);
            inMemoryWallet.setPositionValue(BigDecimal.ZERO);
            
            // Initialize with some default holdings
            String[] symbols = {"BTC", "ETH", "BNB", "ADA", "SOL"};
            for (String symbol : symbols) {
                inMemoryHoldings.put(symbol, BigDecimal.ZERO);
            }
            
            System.out.println("In-memory wallet initialized with balance: $" + INITIAL_BALANCE);
        }
    }
    
    /**
     * Get current wallet information
     * @return WalletInfo object with current wallet status
     */
    @Transactional(readOnly = true)
    public WalletInfo getWalletInfo() {
        try {
            Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
            
            List<CryptoHolding> holdings = cryptoHoldingRepository.findByWalletId(wallet.getId());
            Map<String, BigDecimal> holdingsMap = holdings.stream()
                .collect(Collectors.toMap(CryptoHolding::getSymbol, CryptoHolding::getAmount));
            
            BigDecimal totalEquity = wallet.getAvailableBalance().add(wallet.getPositionValue());
            
            return new WalletInfo(
                wallet.getAvailableBalance(), 
                wallet.getPositionValue(), 
                totalEquity, 
                holdingsMap
            );
        } catch (Exception e) {
            System.err.println("Failed to get wallet info from database: " + e.getMessage());
            // Fallback to in-memory wallet
            return getInMemoryWalletInfo();
        }
    }
    
    /**
     * Get wallet info from in-memory fallback
     */
    private WalletInfo getInMemoryWalletInfo() {
        if (inMemoryWallet == null) {
            initializeInMemoryWallet();
        }
        
        BigDecimal totalEquity = inMemoryWallet.getAvailableBalance().add(inMemoryWallet.getPositionValue());
        
        return new WalletInfo(
            inMemoryWallet.getAvailableBalance(), 
            inMemoryWallet.getPositionValue(), 
            totalEquity, 
            new ConcurrentHashMap<>(inMemoryHoldings)
        );
    }
    
    /**
     * Update position value
     * @param value New position value
     */
    @Transactional
    public void updatePositionValue(double value) {
        try {
            Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
            
            wallet.setPositionValue(BigDecimal.valueOf(value));
            walletRepository.save(wallet);
        } catch (Exception e) {
            System.err.println("Failed to update position value in database: " + e.getMessage());
            // Fallback to in-memory wallet
            if (inMemoryWallet != null) {
                inMemoryWallet.setPositionValue(BigDecimal.valueOf(value));
            }
        }
    }
    
    /**
     * Add funds to wallet
     * @param amount Amount to deposit
     */
    @Transactional
    public void deposit(double amount) {
        System.out.println("Attempting to deposit $" + amount + " to wallet");
        if (amount > 0) {
            try {
                Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                    .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
                
                BigDecimal oldBalance = wallet.getAvailableBalance();
                wallet.setAvailableBalance(wallet.getAvailableBalance().add(BigDecimal.valueOf(amount)));
                walletRepository.save(wallet);
                System.out.println("Deposited $" + amount + " to wallet. Old balance: $" + oldBalance + ", New balance: $" + wallet.getAvailableBalance());
            } catch (Exception e) {
                System.err.println("Failed to deposit in database: " + e.getMessage());
                e.printStackTrace();
                // Fallback to in-memory wallet
                if (inMemoryWallet != null) {
                    BigDecimal oldBalance = inMemoryWallet.getAvailableBalance();
                    inMemoryWallet.setAvailableBalance(inMemoryWallet.getAvailableBalance().add(BigDecimal.valueOf(amount)));
                    System.out.println("Deposited $" + amount + " to in-memory wallet. Old balance: $" + oldBalance + ", New balance: $" + inMemoryWallet.getAvailableBalance());
                }
            }
        } else if (amount < 0) {
            // Handle negative amounts as withdrawals
            System.out.println("Negative amount detected, treating as withdrawal: $" + (-amount));
            withdraw(-amount);
        } else {
            System.out.println("Zero amount deposit, no action taken");
        }
    }
    
    /**
     * Withdraw funds from wallet
     * @param amount Amount to withdraw
     * @return true if withdrawal successful, false otherwise
     */
    @Transactional
    public boolean withdraw(double amount) {
        System.out.println("Attempting to withdraw $" + amount + " from wallet");
        if (amount > 0) {
            try {
                Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                    .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
                
                BigDecimal amountBigDecimal = BigDecimal.valueOf(amount);
                BigDecimal oldBalance = wallet.getAvailableBalance();
                if (wallet.getAvailableBalance().compareTo(amountBigDecimal) >= 0) {
                    wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amountBigDecimal));
                    walletRepository.save(wallet);
                    System.out.println("Withdrew $" + amount + " from wallet. Old balance: $" + oldBalance + ", New balance: $" + wallet.getAvailableBalance());
                    return true;
                } else {
                    System.out.println("Insufficient funds in wallet. Available: $" + wallet.getAvailableBalance() + ", Requested: $" + amount);
                    return false;
                }
            } catch (Exception e) {
                System.err.println("Failed to withdraw from database: " + e.getMessage());
                e.printStackTrace();
                // Fallback to in-memory wallet
                if (inMemoryWallet != null) {
                    BigDecimal amountBigDecimal = BigDecimal.valueOf(amount);
                    BigDecimal oldBalance = inMemoryWallet.getAvailableBalance();
                    if (inMemoryWallet.getAvailableBalance().compareTo(amountBigDecimal) >= 0) {
                        inMemoryWallet.setAvailableBalance(inMemoryWallet.getAvailableBalance().subtract(amountBigDecimal));
                        System.out.println("Withdrew $" + amount + " from in-memory wallet. Old balance: $" + oldBalance + ", New balance: $" + inMemoryWallet.getAvailableBalance());
                        return true;
                    } else {
                        System.out.println("Insufficient funds in in-memory wallet. Available: $" + inMemoryWallet.getAvailableBalance() + ", Requested: $" + amount);
                        return false;
                    }
                }
                return false;
            }
        }
        System.out.println("Invalid withdrawal amount: $" + amount);
        return false;
    }
    
    /**
     * Update cryptocurrency holding
     * @param symbol Cryptocurrency symbol
     * @param amount Amount to add/subtract
     */
    @Transactional
    public void updateCryptoHolding(String symbol, double amount) {
        try {
            Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
            
            // Update the holding amount
            CryptoHolding holding = cryptoHoldingRepository.findByWalletIdAndSymbol(wallet.getId(), symbol.toUpperCase())
                .orElseGet(() -> {
                    // Create new holding if it doesn't exist
                    CryptoHolding newHolding = new CryptoHolding();
                    newHolding.setWalletId(wallet.getId());
                    newHolding.setSymbol(symbol.toUpperCase());
                    newHolding.setAmount(BigDecimal.ZERO);
                    return cryptoHoldingRepository.save(newHolding);
                });
            
            holding.setAmount(holding.getAmount().add(BigDecimal.valueOf(amount)));
            cryptoHoldingRepository.save(holding);
            
            // Delete holding if amount is zero
            if (holding.getAmount().compareTo(BigDecimal.ZERO) == 0) {
                cryptoHoldingRepository.delete(holding);
            }
        } catch (Exception e) {
            System.err.println("Failed to update crypto holding in database: " + e.getMessage());
            // Fallback to in-memory holdings
            String symbolUpper = symbol.toUpperCase();
            inMemoryHoldings.merge(symbolUpper, BigDecimal.valueOf(amount), BigDecimal::add);
            
            // Remove if amount is zero
            if (inMemoryHoldings.get(symbolUpper).compareTo(BigDecimal.ZERO) == 0) {
                inMemoryHoldings.remove(symbolUpper);
            }
        }
    }
    
    /**
     * Get available balance
     * @return Available balance
     */
    @Transactional(readOnly = true)
    public double getAvailableBalance() {
        try {
            Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
            return wallet.getAvailableBalance().doubleValue();
        } catch (Exception e) {
            System.err.println("Failed to get available balance from database: " + e.getMessage());
            // Fallback to in-memory wallet
            if (inMemoryWallet != null) {
                return inMemoryWallet.getAvailableBalance().doubleValue();
            }
            return 0.0;
        }
    }
    
    /**
     * Get total equity
     * @return Total equity (available balance + position value)
     */
    @Transactional(readOnly = true)
    public double getTotalEquity() {
        try {
            Wallet wallet = walletRepository.findByUserId(DEFAULT_USER_ID)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + DEFAULT_USER_ID));
            return wallet.getAvailableBalance().add(wallet.getPositionValue()).doubleValue();
        } catch (Exception e) {
            System.err.println("Failed to get total equity from database: " + e.getMessage());
            // Fallback to in-memory wallet
            if (inMemoryWallet != null) {
                return inMemoryWallet.getAvailableBalance().add(inMemoryWallet.getPositionValue()).doubleValue();
            }
            return 0.0;
        }
    }
}