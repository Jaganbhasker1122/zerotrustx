package com.zerotrust.controller;

import com.zerotrust.risk.RiskEngine;
import com.zerotrust.websocket.WebSocketEventBroadcaster;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/attack-simulation")
@CrossOrigin(origins = "*")
public class AttackSimulationController {

    private final RiskEngine riskEngine;
    private final WebSocketEventBroadcaster broadcaster;
    private final Map<String, Integer> attackAttempts = Collections.synchronizedMap(new HashMap<>());

    public AttackSimulationController(RiskEngine riskEngine, WebSocketEventBroadcaster broadcaster) {
        this.riskEngine = riskEngine;
        this.broadcaster = broadcaster;
    }

    @PostMapping("/sql-injection")
    public ResponseEntity<?> simulateSqlInjection(@RequestBody AttackRequest request) {
        String userId = request.userId;
        riskEngine.updateIpReputation(request.ipAddress, 85);
        
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            userId, request.role, "UNKNOWN_ZONE", "BLOCKED", 85, 
            "SQL Injection attempt detected: " + request.payload
        ));
        
        broadcaster.broadcastAlert("SQL_INJECTION_DETECTED", userId, 90);
        
        trackAttack("sql_injection");
        
        return ResponseEntity.ok(new AttackResponse("SQL Injection", "DETECTED_AND_BLOCKED", 85, 
            "Malicious SQL pattern identified and request blocked"));
    }

    @PostMapping("/xss-attack")
    public ResponseEntity<?> simulateXssAttack(@RequestBody AttackRequest request) {
        String userId = request.userId;
        
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            userId, request.role, "UNKNOWN_ZONE", "BLOCKED", 80,
            "XSS attack attempt detected: " + request.payload
        ));
        
        broadcaster.broadcastAlert("XSS_DETECTED", userId, 85);
        
        trackAttack("xss");
        
        return ResponseEntity.ok(new AttackResponse("XSS Attack", "DETECTED_AND_BLOCKED", 80,
            "JavaScript injection pattern blocked at WAF layer"));
    }

    @PostMapping("/brute-force")
    public ResponseEntity<?> simulateBruteForce(@RequestBody AttackRequest request) {
        String userId = request.userId;
        
        for (int i = 0; i < 5; i++) {
            riskEngine.recordFailedLogin(userId);
        }
        
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            userId, request.role, "AUTH_ZONE", "BLOCKED", 75,
            "Brute force attack detected: " + 5 + " failed attempts"
        ));
        
        broadcaster.broadcastAlert("BRUTE_FORCE_DETECTED", userId, 80);
        
        trackAttack("brute_force");
        
        return ResponseEntity.ok(new AttackResponse("Brute Force", "DETECTED_AND_BLOCKED", 75,
            "Account temporarily locked after multiple failed login attempts"));
    }

    @PostMapping("/token-replay")
    public ResponseEntity<?> simulateTokenReplay(@RequestBody AttackRequest request) {
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            request.userId, request.role, "INTERNAL_API_ZONE", "BLOCKED", 95,
            "JWT token replay attack detected"
        ));
        
        broadcaster.broadcastAlert("TOKEN_REPLAY_DETECTED", request.userId, 95);
        
        trackAttack("token_replay");
        
        return ResponseEntity.ok(new AttackResponse("Token Replay", "DETECTED_AND_BLOCKED", 95,
            "Token reuse detected - session invalidated"));
    }

    @PostMapping("/unauthorized-zone-access")
    public ResponseEntity<?> simulateUnauthorizedZoneAccess(@RequestBody AttackRequest request) {
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            request.userId, request.role, request.targetZone, "BLOCKED", 70,
            "Unauthorized zone access attempt: " + request.role + " trying to access " + request.targetZone
        ));
        
        broadcaster.broadcastAlert("UNAUTHORIZED_ZONE_ACCESS", request.userId, 75);
        
        trackAttack("unauthorized_zone");
        
        return ResponseEntity.ok(new AttackResponse("Unauthorized Zone Access", "BLOCKED", 70,
            "Zone access denied based on role: " + request.role));
    }

    @PostMapping("/suspicious-ip-login")
    public ResponseEntity<?> simulateSuspiciousIpLogin(@RequestBody AttackRequest request) {
        riskEngine.updateIpReputation(request.ipAddress, 80);
        
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            request.userId, request.role, "AUTH_ZONE", "STEP_UP_VERIFICATION", 65,
            "Login from suspicious IP detected: " + request.ipAddress
        ));
        
        broadcaster.broadcastAlert("SUSPICIOUS_LOGIN", request.userId, 70);
        
        trackAttack("suspicious_ip");
        
        return ResponseEntity.ok(new AttackResponse("Suspicious IP Login", "REQUIRES_MFA", 65,
            "Login from unknown location - additional verification required"));
    }

    @PostMapping("/device-fingerprint-change")
    public ResponseEntity<?> simulateDeviceChange(@RequestBody AttackRequest request) {
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            request.userId, request.role, "AUTH_ZONE", "STEP_UP_VERIFICATION", 50,
            "Device fingerprint change detected"
        ));
        
        broadcaster.broadcastAlert("DEVICE_CHANGE", request.userId, 55);
        
        trackAttack("device_change");
        
        return ResponseEntity.ok(new AttackResponse("Device Change", "REQUIRES_MFA", 50,
            "Unrecognized device - please verify your identity"));
    }

    @GetMapping("/attack-statistics")
    public ResponseEntity<?> getAttackStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAttacks", attackAttempts.values().stream().mapToInt(Integer::intValue).sum());
        stats.put("attacks", new HashMap<>(attackAttempts));
        stats.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/recent-events")
    public ResponseEntity<?> getRecentEvents() {
        List<WebSocketEventBroadcaster.SecurityEvent> events = broadcaster.getEventHistory();
        return ResponseEntity.ok(events.subList(Math.max(0, events.size() - 50), events.size()));
    }

    private void trackAttack(String type) {
        attackAttempts.put(type, attackAttempts.getOrDefault(type, 0) + 1);
    }

    public static class AttackRequest {
        public String userId;
        public String role;
        public String ipAddress;
        public String payload;
        public String targetZone;
    }

    public static class AttackResponse {
        public String attackType;
        public String status;
        public int riskScore;
        public String details;

        public AttackResponse(String attackType, String status, int riskScore, String details) {
            this.attackType = attackType;
            this.status = status;
            this.riskScore = riskScore;
            this.details = details;
        }
    }
}
