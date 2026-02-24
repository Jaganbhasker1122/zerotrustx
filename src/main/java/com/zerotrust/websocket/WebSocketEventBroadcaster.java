package com.zerotrust.websocket;

import com.google.gson.Gson;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class WebSocketEventBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;
    private final List<SecurityEvent> eventHistory = new CopyOnWriteArrayList<>();
    private final Gson gson = new Gson();
    private static final int MAX_HISTORY = 500;

    public WebSocketEventBroadcaster(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastSecurityEvent(SecurityEvent event) {
        eventHistory.add(event);
        if (eventHistory.size() > MAX_HISTORY) {
            eventHistory.remove(0);
        }
        messagingTemplate.convertAndSend("/topic/security-events", event);
    }

    public void broadcastRiskUpdate(String userId, int riskScore, String riskLevel) {
        RiskUpdate update = new RiskUpdate(userId, riskScore, riskLevel, System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/risk-updates", update);
    }

    public void broadcastAlert(String alertType, String userId, int severity) {
        Alert alert = new Alert(alertType, userId, severity, System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/alerts", alert);
    }

    public void broadcastSessionUpdate(SessionUpdate update) {
        messagingTemplate.convertAndSend("/topic/session-updates", update);
    }

    public void broadcastZoneAccess(String zone, String user, String action, boolean allowed) {
        ZoneAccessEvent event = new ZoneAccessEvent(zone, user, action, allowed, System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/zone-access", event);
    }

    public List<SecurityEvent> getEventHistory() {
        return new ArrayList<>(eventHistory);
    }

    public static class SecurityEvent {
        public String userId;
        public String role;
        public String zone;
        public String action;
        public int riskScore;
        public String reason;
        public long timestamp;

        public SecurityEvent(String userId, String role, String zone, String action, int riskScore, String reason) {
            this.userId = userId;
            this.role = role;
            this.zone = zone;
            this.action = action;
            this.riskScore = riskScore;
            this.reason = reason;
            this.timestamp = System.currentTimeMillis();
        }
    }

    public static class RiskUpdate {
        public String userId;
        public int riskScore;
        public String riskLevel;
        public long timestamp;

        public RiskUpdate(String userId, int riskScore, String riskLevel, long timestamp) {
            this.userId = userId;
            this.riskScore = riskScore;
            this.riskLevel = riskLevel;
            this.timestamp = timestamp;
        }
    }

    public static class Alert {
        public String type;
        public String userId;
        public int severity;
        public long timestamp;

        public Alert(String type, String userId, int severity, long timestamp) {
            this.type = type;
            this.userId = userId;
            this.severity = severity;
            this.timestamp = timestamp;
        }
    }

    public static class SessionUpdate {
        public String userId;
        public String status;
        public String role;
        public String ipAddress;
        public String deviceId;
        public long loginTime;
        public int currentRiskScore;

        public SessionUpdate() {}
        
        public SessionUpdate(String userId, String status, String role, String ipAddress, 
                            String deviceId, long loginTime, int currentRiskScore) {
            this.userId = userId;
            this.status = status;
            this.role = role;
            this.ipAddress = ipAddress;
            this.deviceId = deviceId;
            this.loginTime = loginTime;
            this.currentRiskScore = currentRiskScore;
        }
    }

    public static class ZoneAccessEvent {
        public String zone;
        public String user;
        public String action;
        public boolean allowed;
        public long timestamp;

        public ZoneAccessEvent(String zone, String user, String action, boolean allowed, long timestamp) {
            this.zone = zone;
            this.user = user;
            this.action = action;
            this.allowed = allowed;
            this.timestamp = timestamp;
        }
    }
}
