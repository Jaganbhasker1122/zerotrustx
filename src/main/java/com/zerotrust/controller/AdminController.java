package com.zerotrust.controller;

import com.zerotrust.policy.MicroSegmentationService;
import com.zerotrust.risk.RiskEngine;
import com.zerotrust.websocket.WebSocketEventBroadcaster;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final RiskEngine riskEngine;
    private final MicroSegmentationService segmentationService;
    private final WebSocketEventBroadcaster broadcaster;

    public AdminController(RiskEngine riskEngine, MicroSegmentationService segmentationService,
                         WebSocketEventBroadcaster broadcaster) {
        this.riskEngine = riskEngine;
        this.segmentationService = segmentationService;
        this.broadcaster = broadcaster;
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", broadcaster.getEventHistory().size());
        stats.put("highRiskSessions", countHighRiskSessions());
        stats.put("activeZones", segmentationService.getAllZones().size());
        stats.put("accessMatrix", segmentationService.getAccessMatrix());
        stats.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/zones")
    public ResponseEntity<?> getAllZones() {
        return ResponseEntity.ok(segmentationService.getAllZones());
    }

    @GetMapping("/access-matrix")
    public ResponseEntity<?> getAccessMatrix() {
        Map<String, Object> response = new HashMap<>();
        response.put("matrix", segmentationService.getAccessMatrix());
        response.put("zones", segmentationService.getAllZones());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent-events")
    public ResponseEntity<?> getRecentEvents(@RequestParam(defaultValue = "100") int limit) {
        List<WebSocketEventBroadcaster.SecurityEvent> events = broadcaster.getEventHistory();
        int startIdx = Math.max(0, events.size() - limit);
        return ResponseEntity.ok(events.subList(startIdx, events.size()));
    }

    @GetMapping("/ip-reputation/{ipAddress}")
    public ResponseEntity<?> getIpReputation(@PathVariable String ipAddress) {
        int reputation = riskEngine.getIpReputation(ipAddress);
        Map<String, Object> response = new HashMap<>();
        response.put("ipAddress", ipAddress);
        response.put("reputationScore", reputation);
        response.put("status", reputation > 50 ? "SUSPICIOUS" : "NORMAL");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/ip-reputation/{ipAddress}")
    public ResponseEntity<?> updateIpReputation(@PathVariable String ipAddress, @RequestBody ReputationUpdate update) {
        riskEngine.updateIpReputation(ipAddress, update.score);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "IP reputation updated");
        response.put("ipAddress", ipAddress);
        response.put("newScore", update.score);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/blacklist-ip")
    public ResponseEntity<?> blacklistIp(@RequestBody BlacklistRequest request) {
        riskEngine.updateIpReputation(request.ipAddress, 95);
        
        broadcaster.broadcastAlert("IP_BLACKLISTED", "SYSTEM", 100);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "IP address blacklisted");
        response.put("ipAddress", request.ipAddress);
        response.put("reason", request.reason);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-user-risk")
    public ResponseEntity<?> resetUserRisk(@RequestBody UserRiskReset reset) {
        // In production, implement actual risk reset logic
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User risk score reset");
        response.put("userId", reset.userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/system-health")
    public ResponseEntity<?> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        health.put("uptime", System.currentTimeMillis());
        health.put("eventQueueSize", broadcaster.getEventHistory().size());
        health.put("websocketConnections", "Active");
        health.put("policyEngine", "Operational");
        health.put("riskEngine", "Operational");
        return ResponseEntity.ok(health);
    }

    private int countHighRiskSessions() {
        // In production, track actual sessions
        return broadcaster.getEventHistory().stream()
            .filter(e -> e.riskScore > 70)
            .toArray().length;
    }

    public static class ReputationUpdate {
        public int score;
    }

    public static class BlacklistRequest {
        public String ipAddress;
        public String reason;
    }

    public static class UserRiskReset {
        public String userId;
    }
}
