package com.zerotrust;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.Configuration;

@SpringBootApplication
@EnableScheduling
public class ZeroTrustApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZeroTrustApplication.class, args);
        System.out.println("""
            
            ╔═══════════════════════════════════════════════════════╗
            ║           ZeroTrustX Framework v1.0.0                ║
            ║     Enterprise Zero-Trust Micro-Segmentation         ║
            ╚═══════════════════════════════════════════════════════╝
            
            🔐 System Initialized
            📡 WebSocket Server: ws://localhost:8080/ws
            🎯 API Endpoint: http://localhost:8080/api
            📊 Dashboard: http://localhost:8080/dashboard
            
            """);
    }
}
