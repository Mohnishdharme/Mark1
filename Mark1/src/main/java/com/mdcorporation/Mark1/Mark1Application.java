package com.mdcorporation.Mark1;

import com.mdcorporation.Mark1.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class Mark1Application {
    
    @Autowired
    private WalletService walletService;
    
    public static void main(String[] args) {
        SpringApplication.run(Mark1Application.class, args);
    }
    
    @Bean
    public StandardWebSocketClient webSocketClient() {
        return new StandardWebSocketClient();
    }
    
    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }
    
    @PostConstruct
    public void init() {
        try {
            // Initialize wallet
            walletService.initializeWallet();
        } catch (Exception e) {
            System.err.println("Failed to initialize wallet: " + e.getMessage());
            e.printStackTrace();
            // Continue without wallet initialization
        }
    }
}