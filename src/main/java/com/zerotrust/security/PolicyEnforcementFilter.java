package com.zerotrust.security;

import com.zerotrust.policy.PolicyDecisionPoint;
import com.zerotrust.policy.PolicyDecisionPoint.PolicyDecision;
import com.zerotrust.risk.RiskEngine;
import com.zerotrust.websocket.WebSocketEventBroadcaster;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@Component
public class PolicyEnforcementFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final PolicyDecisionPoint pdp;
    private final WebSocketEventBroadcaster broadcaster;
    private final Map<String, List<String>> userEventLog = Collections.synchronizedMap(new HashMap<>());
    private final Map<String, String> sessionDeviceMap = Collections.synchronizedMap(new HashMap<>());

    public PolicyEnforcementFilter(JwtTokenProvider tokenProvider, PolicyDecisionPoint pdp, 
                                   WebSocketEventBroadcaster broadcaster) {
        this.tokenProvider = tokenProvider;
        this.pdp = pdp;
        this.broadcaster = broadcaster;
    }
    @Override
protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return path.startsWith("/ws") ||
           path.startsWith("/topic") ||
           path.startsWith("/app");
}

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Skip static resources and public endpoints
        if (isPublicEndpoint(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);
        String ipAddress = getClientIp(request);

        if (token == null) {
            handleUnauthorized(response, "No JWT token provided");
            return;
        }

        if (!tokenProvider.validateToken(token)) {
            handleUnauthorized(response, "Invalid or expired JWT token");
            return;
        }

        String userId = tokenProvider.getUserIdFromToken(token);
        String role = tokenProvider.getRoleFromToken(token);
        String deviceId = tokenProvider.getDeviceIdFromToken(token);
        String tokenIp = tokenProvider.getIpFromToken(token);

        // IP Mismatch Detection
        if (!ipAddress.equals(tokenIp)) {
            userEventLog.computeIfAbsent(userId, k -> new ArrayList<>()).add("suspicious_ip_login");
        }

        // Get event log for user
        List<String> recentEvents = userEventLog.getOrDefault(userId, new ArrayList<>());

        // Policy evaluation
        PolicyDecision decision = pdp.evaluate(userId, role, path, ipAddress, deviceId, new ArrayList<>(recentEvents));

        // Log decision
        logger.info("Policy Decision: " + decision);

        // Broadcast to dashboard
        broadcaster.broadcastSecurityEvent(new WebSocketEventBroadcaster.SecurityEvent(
            userId, role, decision.targetZone, decision.action.toString(), 
            decision.riskScore, decision.reason
        ));

        // Enforce decision
        switch (decision.action) {
            case BLOCK:
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"error\": \"" + decision.reason + "\", \"riskScore\": " + decision.riskScore + "}");
                userEventLog.computeIfAbsent(userId, k -> new ArrayList<>()).add("blocked_request");
                broadcaster.broadcastAlert("HIGH_RISK_BLOCKED", userId, decision.riskScore);
                break;
                
            case DENY_ACCESS:
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"error\": \"" + decision.reason + "\"}");
                userEventLog.computeIfAbsent(userId, k -> new ArrayList<>()).add("unauthorized_zone_access");
                break;
                
            case STEP_UP_VERIFICATION:
                response.setStatus(HttpServletResponse.SC_ACCEPTED);
                response.getWriter().write("{\"status\": \"mfa_required\", \"riskScore\": " + decision.riskScore + ", \"reason\": \"" + decision.reason + "\"}");
                userEventLog.computeIfAbsent(userId, k -> new ArrayList<>()).add("mfa_triggered");
                break;
                
            case ALLOW:
            default:
                filterChain.doFilter(request, response);
                break;
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String[] headers = {"X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"};
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    private void handleUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }

   private boolean isPublicEndpoint(String path) {
    return path.startsWith("/api/auth/") ||
           path.startsWith("/api/public/") ||
           path.startsWith("/api/admin/") ||              // allow dashboard admin APIs
           path.startsWith("/api/attack-simulation/") || // allow attack simulation
           path.startsWith("/ws") ||                      // allow WebSocket handshake
           path.startsWith("/topic") ||
           path.startsWith("/app") ||
           path.startsWith("/static/") ||
           path.startsWith("/dashboard") ||
           path.startsWith("/portal") ||
           path.equals("/") ||
           path.startsWith("/favicon");
}

    public Map<String, List<String>> getUserEventLog() {
        return new HashMap<>(userEventLog);
    }

    public void clearEventLog(String userId) {
        userEventLog.remove(userId);
    }
}
