package com.zerotrust.policy;

import com.zerotrust.risk.RiskEngine;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class PolicyDecisionPoint {

    private final RiskEngine riskEngine;
    private final MicroSegmentationService segmentationService;

    public PolicyDecisionPoint(RiskEngine riskEngine, MicroSegmentationService segmentationService) {
        this.riskEngine = riskEngine;
        this.segmentationService = segmentationService;
    }

    public PolicyDecision evaluate(String userId, String role, String requestPath, 
                                   String ipAddress, String deviceId, List<String> recentEvents) {
        
        // Validate zone access
        String targetZone = extractZoneFromPath(requestPath);
        boolean hasZoneAccess = segmentationService.canAccessZone(role, targetZone);
        
        if (!hasZoneAccess) {
            recentEvents.add("unauthorized_zone");
        }

        // Calculate risk
        RiskEngine.RiskScore risk = riskEngine.calculateRisk(userId, role, ipAddress, deviceId, recentEvents);

        // Make decision
        PolicyDecision decision = new PolicyDecision();
        decision.userId = userId;
        decision.role = role;
        decision.targetZone = targetZone;
        decision.riskScore = risk.totalScore;
        decision.riskLevel = risk.level;
        decision.timestamp = System.currentTimeMillis();

        // Decision logic
        if (risk.totalScore >= 70) {
            decision.action = PolicyAction.BLOCK;
            decision.reason = "High risk score: " + risk.totalScore + " (Threat: " + 
                             (int)risk.threatScore + ", Behavior: " + (int)risk.behaviorScore + 
                             ", Context: " + (int)risk.contextScore + ")";
        } else if (risk.totalScore >= 40) {
            decision.action = PolicyAction.STEP_UP_VERIFICATION;
            decision.reason = "Medium risk score: " + risk.totalScore + " - Requires MFA";
        } else if (!hasZoneAccess) {
            decision.action = PolicyAction.DENY_ACCESS;
            decision.reason = "Zone access denied for role: " + role + " to zone: " + targetZone;
        } else {
            decision.action = PolicyAction.ALLOW;
            decision.reason = "Access granted - Low risk";
        }

        return decision;
    }

    private String extractZoneFromPath(String path) {
        if (path.contains("/student")) return "STUDENT_ZONE";
        if (path.contains("/faculty")) return "FACULTY_ZONE";
        if (path.contains("/admin")) return "ADMIN_ZONE";
        if (path.contains("/finance")) return "FINANCE_ZONE";
        if (path.contains("/api")) return "INTERNAL_API_ZONE";
        return "UNKNOWN_ZONE";
    }

    public static class PolicyDecision {
        public String userId;
        public String role;
        public String targetZone;
        public int riskScore;
        public RiskEngine.RiskLevel riskLevel;
        public PolicyAction action;
        public String reason;
        public long timestamp;

        @Override
        public String toString() {
            return "PolicyDecision{" +
                    "userId='" + userId + '\'' +
                    ", role='" + role + '\'' +
                    ", targetZone='" + targetZone + '\'' +
                    ", riskScore=" + riskScore +
                    ", action=" + action +
                    ", reason='" + reason + '\'' +
                    '}';
        }
    }

    public enum PolicyAction {
        ALLOW, DENY_ACCESS, STEP_UP_VERIFICATION, BLOCK
    }
}
