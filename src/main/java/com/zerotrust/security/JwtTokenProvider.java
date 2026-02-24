package com.zerotrust.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import javax.crypto.SecretKey;

@Service
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expirationMs;
    private final Set<String> revokedTokens = Collections.synchronizedSet(new HashSet<>());

    public JwtTokenProvider(
            @Value("${jwt.secret:ZeroTrustXSecretKeyForEnterpriseMicroSegmentationFramework2024}") String secret,
            @Value("${jwt.expiration:3600000}") long expirationMs) {

        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMs = expirationMs;
    }

    public String generateToken(String userId, String role, String deviceId, String ipAddress) {

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setSubject(userId)
                .claim("role", role)
                .claim("deviceId", deviceId)
                .claim("ipAddress", ipAddress)
                .claim("issuedAt", System.currentTimeMillis())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            if (revokedTokens.contains(token)) {
                return false;
            }

            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);

            return true;

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getUserIdFromToken(String token) {
        return getClaims(token).getSubject();
    }

    public String getRoleFromToken(String token) {
        return (String) getClaims(token).get("role");
    }

    public String getDeviceIdFromToken(String token) {
        return (String) getClaims(token).get("deviceId");
    }

    public String getIpFromToken(String token) {
        return (String) getClaims(token).get("ipAddress");
    }

    public void revokeToken(String token) {
        revokedTokens.add(token);
    }

    public boolean isTokenRevoked(String token) {
        return revokedTokens.contains(token);
    }
}