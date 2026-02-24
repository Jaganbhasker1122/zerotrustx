package com.zerotrust.controller;

import com.zerotrust.security.JwtTokenProvider;
import com.zerotrust.risk.RiskEngine;
import com.zerotrust.websocket.WebSocketEventBroadcaster;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final JwtTokenProvider tokenProvider;
    private final RiskEngine riskEngine;
    private final WebSocketEventBroadcaster broadcaster;
    private final Map<String, UserCredentials> userStore = new HashMap<>();

    public AuthController(JwtTokenProvider tokenProvider, RiskEngine riskEngine, 
                         WebSocketEventBroadcaster broadcaster) {
        this.tokenProvider = tokenProvider;
        this.riskEngine = riskEngine;
        this.broadcaster = broadcaster;
        initializeUserStore();
    }

    private void initializeUserStore() {
        userStore.put("student1", new UserCredentials("student1", "password123", "student"));
        userStore.put("faculty1", new UserCredentials("faculty1", "password123", "faculty"));
        userStore.put("admin1", new UserCredentials("admin1", "password123", "admin"));
        userStore.put("finance1", new UserCredentials("finance1", "password123", "finance"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        UserCredentials user = userStore.get(request.username);

        if (user == null || !user.password.equals(request.password)) {
            riskEngine.recordFailedLogin(request.username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid credentials"));
        }

        String deviceId = request.deviceId != null ? request.deviceId : UUID.randomUUID().toString();
        String token = tokenProvider.generateToken(request.username, user.role, deviceId, request.ipAddress);

        riskEngine.recordSuccessfulLogin(request.username);

        // Broadcast login event
        broadcaster.broadcastSessionUpdate(new WebSocketEventBroadcaster.SessionUpdate(
            request.username, "LOGGED_IN", user.role, request.ipAddress, deviceId, System.currentTimeMillis(), 0
        ));

        return ResponseEntity.ok(new LoginResponse(token, request.username, user.role, deviceId));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenProvider.revokeToken(token);
            return ResponseEntity.ok(new SuccessResponse("Logged out successfully"));
        }
        return ResponseEntity.badRequest().body(new ErrorResponse("Invalid token"));
    }

    @PostMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("No token provided"));
        }

        String token = authHeader.substring(7);
        if (!tokenProvider.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Token is invalid or expired"));
        }

        String userId = tokenProvider.getUserIdFromToken(token);
        String role = tokenProvider.getRoleFromToken(token);

        return ResponseEntity.ok(new TokenValidationResponse(userId, role, true));
    }

    @PostMapping("/mfa-verify")
    public ResponseEntity<?> verifyMfa(@RequestBody MfaRequest request) {
        // Simplified MFA - in production, integrate with actual MFA provider
        if ("000000".equals(request.code)) {
            return ResponseEntity.ok(new SuccessResponse("MFA verified successfully"));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Invalid MFA code"));
    }

    // Supporting classes
    public static class LoginRequest {
        public String username;
        public String password;
        public String ipAddress;
        public String deviceId;
    }

    public static class LoginResponse {
        public String token;
        public String username;
        public String role;
        public String deviceId;

        public LoginResponse(String token, String username, String role, String deviceId) {
            this.token = token;
            this.username = username;
            this.role = role;
            this.deviceId = deviceId;
        }
    }

    public static class TokenValidationResponse {
        public String userId;
        public String role;
        public boolean valid;

        public TokenValidationResponse(String userId, String role, boolean valid) {
            this.userId = userId;
            this.role = role;
            this.valid = valid;
        }
    }

    public static class MfaRequest {
        public String code;
    }

    public static class SuccessResponse {
        public String message;
        public SuccessResponse(String message) {
            this.message = message;
        }
    }

    public static class ErrorResponse {
        public String error;
        public ErrorResponse(String error) {
            this.error = error;
        }
    }

    private static class UserCredentials {
        String username;
        String password;
        String role;

        UserCredentials(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }
}
