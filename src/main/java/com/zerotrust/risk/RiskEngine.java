package com.zerotrust.risk;

import com.zerotrust.config.RiskConfig;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class RiskEngine {

    private final RiskConfig riskConfig;
    private final Map<String, Integer> ipReputation = Collections.synchronizedMap(new HashMap<>());
    private final Map<String, Long> lastLoginTime = Collections.synchronizedMap(new HashMap<>());
    private final Map<String, Integer> failedAttempts = Collections.synchronizedMap(new HashMap<>());

    public RiskEngine(RiskConfig riskConfig) {
        this.riskConfig = riskConfig;
        initializeBlacklistedIps();
    }

    private void initializeBlacklistedIps() {
        ipReputation.put("192.168.1.100", 80);
        ipReputation.put("10.0.0.50", 75);
        ipReputation.put("172.16.0.1", 70);
    }

    public RiskScore calculateRisk(String userId, String role, String ipAddress, 
                                    String deviceId, List<String> recentEvents) {
        
        double threatScore = calculateThreatScore(recentEvents);
        double behaviorScore = calculateBehaviorScore(userId);
        double contextScore = calculateContextScore(ipAddress, deviceId);
        double roleSensitivity = getRoleSensitivityMultiplier(role);

        // Risk = (ThreatScore × 0.4) + (BehaviorScore × 0.25) + (ContextScore × 0.2) × RoleSensitivity
        double riskValue = ((threatScore * 0.4) + (behaviorScore * 0.25) + (contextScore * 0.2)) * roleSensitivity;
        
        int finalScore = Math.min(100, (int) riskValue);
        RiskLevel level = determineRiskLevel(finalScore);
        
        return new RiskScore(finalScore, level, threatScore, behaviorScore, contextScore, roleSensitivity);
    }

    private double calculateThreatScore(List<String> events) {
        double score = 0;
        for (String event : events) {
            score += getThreatScoreForEvent(event);
        }
        return Math.min(100, score);
    }

    private double getThreatScoreForEvent(String event) {
        return switch (event.toLowerCase()) {
            case "sql_injection" -> 80;
            case "xss" -> 75;
            case "token_replay" -> 90;
            case "brute_force" -> 70;
            case "unauthorized_zone" -> 60;
            case "suspicious_activity" -> 45;
            default -> 20;
        };
    }

    private double calculateBehaviorScore(String userId) {
        int failed = failedAttempts.getOrDefault(userId, 0);
        int failureScore = Math.min(70, failed * 15);
        
        long lastLogin = lastLoginTime.getOrDefault(userId, System.currentTimeMillis());
        long timeSinceLastLogin = System.currentTimeMillis() - lastLogin;
        int timeScore = (timeSinceLastLogin > 86400000) ? 30 : 0; // 24 hours
        
        return Math.min(100, failureScore + timeScore);
    }

    private double calculateContextScore(String ipAddress, String deviceId) {
        double ipScore = ipReputation.getOrDefault(ipAddress, 0);
        double deviceScore = (deviceId == null || deviceId.isEmpty()) ? 40 : 0;
        double unusualTimeScore = isUnusualLoginTime() ? 25 : 0;
        
        return Math.min(100, ipScore + deviceScore + unusualTimeScore);
    }

    private boolean isUnusualLoginTime() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        return hour < 6 || hour > 22; // 10 PM - 6 AM
    }

    private double getRoleSensitivityMultiplier(String role) {
        return switch (role.toLowerCase()) {
            case "student" -> 1.0;
            case "faculty" -> 1.2;
            case "finance" -> 1.4;
            case "admin" -> 1.5;
            default -> 1.0;
        };
    }

    private RiskLevel determineRiskLevel(int score) {
        if (score < 40) {
            return RiskLevel.LOW;
        } else if (score < 70) {
            return RiskLevel.MEDIUM;
        } else {
            return RiskLevel.HIGH;
        }
    }

    public void recordFailedLogin(String userId) {
        failedAttempts.put(userId, failedAttempts.getOrDefault(userId, 0) + 1);
    }

    public void recordSuccessfulLogin(String userId) {
        failedAttempts.put(userId, 0);
        lastLoginTime.put(userId, System.currentTimeMillis());
    }

    public void updateIpReputation(String ipAddress, int score) {
        ipReputation.put(ipAddress, Math.min(100, score));
    }

    public int getIpReputation(String ipAddress) {
        return ipReputation.getOrDefault(ipAddress, 0);
    }

    public static class RiskScore {
        public final int totalScore;
        public final RiskLevel level;
        public final double threatScore;
        public final double behaviorScore;
        public final double contextScore;
        public final double roleSensitivity;

        public RiskScore(int totalScore, RiskLevel level, double threatScore, 
                        double behaviorScore, double contextScore, double roleSensitivity) {
            this.totalScore = totalScore;
            this.level = level;
            this.threatScore = threatScore;
            this.behaviorScore = behaviorScore;
            this.contextScore = contextScore;
            this.roleSensitivity = roleSensitivity;
        }
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }
}
