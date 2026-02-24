# ZeroTrustX Framework v1.0.0
## Enterprise Zero-Trust Micro-Segmentation for Web Applications

![ZeroTrustX](https://img.shields.io/badge/ZeroTrust-Enterprise%20Grade-blue) ![Java](https://img.shields.io/badge/Java-17%2B-brightgreen) ![Spring%20Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)

---

## 📋 Table of Contents
1. [Overview](#overview)
2. [System Architecture](#system-architecture)
3. [Features](#features)
4. [Technology Stack](#technology-stack)
5. [Installation & Setup](#installation--setup)
6. [Running the System](#running-the-system)
7. [Configuration](#configuration)
8. [Demo Scenario](#demo-scenario)
9. [API Documentation](#api-documentation)
10. [WebSocket Events](#websocket-events)
11. [Troubleshooting](#troubleshooting)

---

## Overview

**ZeroTrustX** is a production-ready Zero-Trust Micro-Segmentation Framework designed for enterprise security. It integrates continuous authentication, dynamic risk scoring, policy-based enforcement, and real-time monitoring into a comprehensive security platform.

### Key Capabilities
- **Continuous Authentication**: JWT-based validation with device fingerprinting
- **Dynamic Risk Scoring**: Weighted algorithms for threat, behavior, and context analysis
- **Micro-Segmentation**: Zone-based access control with strict enforcement
- **Real-Time Monitoring**: WebSocket-powered live dashboards and alerts
- **Attack Simulation**: Test security controls with built-in attack scenarios
- **Enterprise UI**: Professional dark-theme dashboards mimicking SaaS products

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Client Layer                             │
│  ┌──────────────┐          ┌──────────────────┐            │
│  │ College      │          │ Security Control │            │
│  │ Portal       │          │ Panel Dashboard  │            │
│  └──────────────┘          └──────────────────┘            │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTPS / WebSocket
                       ▼
┌─────────────────────────────────────────────────────────────┐
│              API Gateway & Enforcement                       │
│  ┌────────────────────────────────────────────────────────┐ │
│  │  Global Servlet Filter (Policy Enforcement Point)     │ │
│  │  - JWT Validation & Replay Detection                  │ │
│  │  - IP Mismatch Detection                              │ │
│  │  - Token Revocation Management                        │ │
│  └────────────────────────────────────────────────────────┘ │
└──────────────────────┬──────────────────────────────────────┘
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Auth Module  │ │Policy Engine │ │Risk Engine   │
│              │ │              │ │              │
│- Login       │ │- PDP (Policy │ │- Threat      │
│- MFA         │ │  Decision)   │ │- Behavior    │
│- Token Mgmt  │ │- PEP (Policy │ │- Context     │
│- Logout      │ │  Enforcement)│ │- Scoring     │
└──────────────┘ └──────────────┘ └──────────────┘
        │              │              │
        └──────────────┼──────────────┘
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Student Zone │ │Faculty Zone  │ │Finance Zone  │
│ (Level 1)    │ │ (Level 2)    │ │ (Level 3)    │
└──────────────┘ └──────────────┘ └──────────────┘
        │              │              │
        └──────────────┼──────────────┘
                       │
        ┌──────────────┴──────────────┐
        ▼                             ▼
┌──────────────────────┐     ┌──────────────────────┐
│  Logging & Monitoring│     │ WebSocket Broadcaster│
│  - Event Logs        │     │ - Real-time Events   │
│  - Audit Trails      │     │ - Risk Updates       │
│  - Analytics         │     │ - Alerts             │
└──────────────────────┘     └──────────────────────┘
```

### Core Components

#### 1. **Identity Provider (JWT)**
- Generates cryptographically signed tokens
- Embeds user role, device ID, IP address
- Supports token revocation and replay detection

#### 2. **Risk Engine**
**Formula**: `Risk = (Threat×0.4 + Behavior×0.25 + Context×0.2) × RoleSensitivity`

**Threat Events**:
- SQL Injection: 80
- XSS: 75
- Token Replay: 90
- Brute Force: 70
- Unauthorized Zone: 60

**Role Sensitivity**:
- Student: 1.0
- Faculty: 1.2
- Finance: 1.4
- Admin: 1.5

**Thresholds**:
- 0-39: Allow
- 40-69: Step-Up Verification
- 70+: Block + Alert

#### 3. **Policy Decision Point (PDP)**
- Evaluates access against rules
- Checks zone permissions
- Calculates risk scores
- Makes authorization decisions

#### 4. **Policy Enforcement Point (Global Filter)**
- Intercepts all requests
- Validates JWT tokens
- Detects IP mismatches
- Enforces policy decisions
- Broadcasts events

#### 5. **Micro-Segmentation Service**
**Access Matrix**:
```
Student  → STUDENT_ZONE
Faculty  → STUDENT_ZONE + FACULTY_ZONE
Finance  → FINANCE_ZONE + INTERNAL_API_ZONE
Admin    → ALL ZONES
```

#### 6. **WebSocket Event Broadcaster**
- Real-time event streaming
- STOMP protocol
- Event history management
- Dashboard synchronization

---

## Features

### ✅ Authentication & Authorization
- JWT-based continuous authentication
- Device fingerprinting
- IP address validation
- Token replay prevention
- Multi-factor authentication (MFA)

### ✅ Risk Scoring
- Weighted threat analysis
- Behavioral anomaly detection
- Context-aware scoring
- Role-based sensitivity multipliers
- Real-time risk updates

### ✅ Micro-Segmentation
- 5 isolated security zones
- Role-based access control (RBAC)
- Zone-level enforcement
- Unauthorized access detection
- Granular policy configuration

### ✅ Real-Time Monitoring
- WebSocket-powered live dashboards
- Event streaming
- Alert system
- Active session tracking
- Risk trend analytics

### ✅ Attack Simulation
- SQL Injection detection
- XSS attack prevention
- Brute force protection
- Token replay detection
- Suspicious IP identification
- Device fingerprint validation

### ✅ Enterprise UI
- Professional dark-theme design
- Responsive layouts
- Interactive charts
- Real-time updates
- Role-specific dashboards

---

## Technology Stack

### Backend
- **Java 17+** - Core language
- **Spring Boot 3.2** - Framework
- **Spring Security** - Authentication/Authorization
- **Spring WebSocket** - Real-time messaging
- **JWT (jjwt)** - Token management
- **STOMP** - Message protocol
- **Gson** - JSON processing
- **Guava** - Utilities

### Frontend
- **HTML5** - Markup
- **CSS3** - Styling (Corporate cybersecurity dark theme)
- **Vanilla JavaScript** - Interaction (no frameworks)
- **Chart.js** - Data visualization
- **SockJS** - WebSocket fallback
- **STOMP.js** - Message protocol

### Deployment
- **Maven** - Build management
- **Spring Boot Embedded Tomcat** - Application server
- **Runs on localhost:8080** - Local testing

---

## Installation & Setup

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- Git
- Modern web browser (Chrome, Firefox, Safari, Edge)

### Step 1: Clone Repository
```bash
git clone <repository-url>
cd zerotrust-framework
```

### Step 2: Build Project
```bash
mvn clean install -DskipTests
```

Output:
```
[INFO] Building zerotrust-framework 1.0.0
[INFO] --------
[INFO] BUILD SUCCESS
```

### Step 3: Project Structure
```
zerotrust-framework/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/zerotrust/
│   │   │   ├── ZeroTrustApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── AttackSimulationController.java
│   │   │   │   └── AdminController.java
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   └── PolicyEnforcementFilter.java
│   │   │   ├── policy/
│   │   │   │   ├── PolicyDecisionPoint.java
│   │   │   │   └── MicroSegmentationService.java
│   │   │   ├── risk/
│   │   │   │   └── RiskEngine.java
│   │   │   ├── websocket/
│   │   │   │   ├── WebSocketConfig.java
│   │   │   │   └── WebSocketEventBroadcaster.java
│   │   │   └── config/
│   │   │       └── RiskConfig.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── portal.html
│   │           └── dashboard.html
│   └── test/
└── logs/
    └── zerotrust.log
```

---

## Running the System

### Start the Backend Server
```bash
mvn spring-boot:run
```

Expected output:
```
╔═══════════════════════════════════════════════════════╗
║           ZeroTrustX Framework v1.0.0                ║
║     Enterprise Zero-Trust Micro-Segmentation         ║
╚═══════════════════════════════════════════════════════╝

🔐 System Initialized
📡 WebSocket Server: ws://localhost:8080/ws
🎯 API Endpoint: http://localhost:8080/api
📊 Dashboard: http://localhost:8080/dashboard

Tomcat started on port(s): 8080 with context path ''
Started ZeroTrustApplication in 3.2 seconds
```

### Access the Portals

#### 1. College Portal
Navigate to: `http://localhost:8080/portal.html`

**Test Credentials**:
| Username | Password | Role |
|----------|----------|------|
| student1 | password123 | Student |
| faculty1 | password123 | Faculty |
| admin1 | password123 | Admin |
| finance1 | password123 | Finance |

#### 2. Security Control Panel
Navigate to: `http://localhost:8080/dashboard.html`

---

## Configuration

### Application Properties (`application.properties`)

```properties
# Server
server.port=8080

# JWT
jwt.secret=YourSecretKeyHere
jwt.expiration=3600000

# Risk Thresholds
risk.thresholds.low=40
risk.thresholds.medium=70
risk.thresholds.high=100

# Risk Weights
risk.weights.threat=0.4
risk.weights.behavior=0.25
risk.weights.context=0.2

# Role Sensitivity
risk.sensitivity.student=1.0
risk.sensitivity.faculty=1.2
risk.sensitivity.finance=1.4
risk.sensitivity.admin=1.5

# Logging
logging.level.com.zerotrust=DEBUG
```

### Customize Risk Scoring
Edit `RiskEngine.java`:
```java
// Modify threat scores
getThreatScoreForEvent(String event) {
    return switch (event.toLowerCase()) {
        case "custom_threat" -> 85; // Add custom threats
        ...
    };
}
```

### Modify Access Matrix
Edit `MicroSegmentationService.java`:
```java
accessMatrix.put("custom_role", new HashSet<>(Arrays.asList(
    "ZONE1", "ZONE2"
)));
```

---

## Demo Scenario

### Narrative for Judges

> "ZeroTrustX demonstrates continuous Zero-Trust enforcement in a college portal environment. Unlike traditional perimeter-based security, we verify every access request in real-time using dynamic risk scoring.
>
> Watch as we simulate realistic attacks and policy violations. The system blocks high-risk activities, triggers MFA for medium-risk scenarios, and maintains a comprehensive audit trail. Our micro-segmentation zones ensure that even compromised credentials cannot access sensitive data without additional verification."

### Step-by-Step Demo

#### **Step 1: Normal Login (Risk Score: 15)**
1. Open http://localhost:8080/portal.html
2. Login as `student1` / `password123`
3. **Observation**: Low risk, device fingerprint captured, immediate access granted
4. Check Security Control Panel → Active Sessions shows "LOGGED IN"

#### **Step 2: Suspicious IP Login (Risk Score: 65)**
1. Stay in Security Control Panel
2. Open developer console (F12)
3. Run attack simulation for "Suspicious IP Login"
4. **Observation**: Risk jumps to 65, system triggers MFA requirement
5. Event feed shows: `[STEP_UP_VERIFICATION] Suspicious IP detected`

#### **Step 3: SQL Injection Attempt (Risk Score: 85)**
1. In Control Panel, click "Attack Simulation"
2. Click "SQL Injection" button
3. **Observation**: 
   - Risk score rises to 85
   - System shows `[BLOCKED]` status
   - Alert animation triggers
   - Event displays: "SQL Injection attempt detected"

#### **Step 4: Unauthorized Zone Access (Risk Score: 70)**
1. Login as `student1`
2. Simulate "Unauthorized Zone Access" attack
3. **Observation**:
   - Student attempting Finance Zone access
   - System blocks based on RBAC
   - Risk score: 70 (High)
   - Event: `[DENY_ACCESS] Zone access denied`

#### **Step 5: Real-Time Dashboard (Complete View)**
1. Open Security Control Panel in separate window
2. Trigger multiple attack simulations
3. **Observation**:
   - Live event feed updates in real-time
   - Risk trend chart shows spikes
   - Risk distribution pie chart updates
   - Active sessions table shows status changes
   - Micro-segmentation zones display access patterns

#### **Step 6: System Health Check**
1. Click "System Health" in Control Panel
2. **Observation**: All components operational
   - Policy Engine: Operational
   - Risk Engine: Operational
   - WebSocket: Connected
   - Event Queue: Active

---

## API Documentation

### Authentication Endpoints

#### POST /api/auth/login
**Request**:
```json
{
  "username": "student1",
  "password": "password123",
  "ipAddress": "192.168.1.100",
  "deviceId": "device_fingerprint_hash"
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "student1",
  "role": "student",
  "deviceId": "abc123xyz"
}
```

#### POST /api/auth/logout
**Headers**: `Authorization: Bearer {token}`

**Response**:
```json
{ "message": "Logged out successfully" }
```

#### POST /api/auth/validate-token
**Headers**: `Authorization: Bearer {token}`

**Response**:
```json
{
  "userId": "student1",
  "role": "student",
  "valid": true
}
```

### Attack Simulation Endpoints

#### POST /api/attack-simulation/sql-injection
#### POST /api/attack-simulation/xss-attack
#### POST /api/attack-simulation/brute-force
#### POST /api/attack-simulation/token-replay
#### POST /api/attack-simulation/unauthorized-zone-access
#### POST /api/attack-simulation/suspicious-ip-login

**Request**:
```json
{
  "userId": "student1",
  "role": "student",
  "ipAddress": "192.168.1.100",
  "payload": "malicious_code",
  "targetZone": "FINANCE_ZONE"
}
```

**Response**:
```json
{
  "attackType": "SQL Injection",
  "status": "DETECTED_AND_BLOCKED",
  "riskScore": 85,
  "details": "Malicious SQL pattern identified..."
}
```

### Admin Endpoints

#### GET /api/admin/dashboard-stats
Returns overall statistics

#### GET /api/admin/zones
Returns all micro-segmentation zones

#### GET /api/admin/access-matrix
Returns role-based access matrix

#### GET /api/admin/recent-events?limit=100
Returns recent security events

#### GET /api/admin/ip-reputation/{ipAddress}
Returns IP reputation score

#### POST /api/admin/ip-reputation/{ipAddress}
Updates IP reputation score

#### POST /api/admin/blacklist-ip
Blacklists an IP address

#### GET /api/admin/system-health
Returns system health status

---

## WebSocket Events

### STOMP Topics

#### /topic/security-events
**Event Structure**:
```json
{
  "userId": "student1",
  "role": "student",
  "zone": "STUDENT_ZONE",
  "action": "ALLOW",
  "riskScore": 25,
  "reason": "Access granted - Low risk",
  "timestamp": 1704067200000
}
```

#### /topic/risk-updates
**Event Structure**:
```json
{
  "userId": "student1",
  "riskScore": 65,
  "riskLevel": "MEDIUM",
  "timestamp": 1704067200000
}
```

#### /topic/alerts
**Event Structure**:
```json
{
  "type": "SQL_INJECTION_DETECTED",
  "userId": "student1",
  "severity": 90,
  "timestamp": 1704067200000
}
```

#### /topic/session-updates
**Event Structure**:
```json
{
  "userId": "student1",
  "status": "LOGGED_IN",
  "role": "student",
  "ipAddress": "192.168.1.100",
  "deviceId": "abc123xyz",
  "loginTime": 1704067200000,
  "currentRiskScore": 25
}
```

### Connect to WebSocket

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, () => {
  stompClient.subscribe('/topic/security-events', (message) => {
    console.log(JSON.parse(message.body));
  });
});
```

---

## Troubleshooting

### Issue: Port 8080 Already in Use
**Solution**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <process_id> /F

# Linux/Mac
lsof -i :8080
kill -9 <process_id>
```

Or change port in `application.properties`:
```properties
server.port=9090
```

### Issue: WebSocket Connection Failed
**Solution**:
1. Verify backend is running
2. Check CORS settings in `WebSocketConfig.java`
3. Browser console should show connection status
4. Ensure SockJS library loaded correctly

### Issue: JWT Token Expired
**Solution**:
1. Token expires after 1 hour (configurable)
2. Login again to get new token
3. Change expiration in `application.properties`:
```properties
jwt.expiration=7200000  # 2 hours
```

### Issue: Cross-Origin (CORS) Errors
**Solution**: Update CORS configuration in `application.properties`:
```properties
cors.allowed-origins=http://localhost:3000,http://example.com
```

### Enable Debug Logging
Edit `application.properties`:
```properties
logging.level.com.zerotrust=DEBUG
logging.level.org.springframework.security=DEBUG
logging.file.name=logs/zerotrust.log
```

View logs:
```bash
tail -f logs/zerotrust.log
```

---

## Security Notes

### Production Deployment
1. **Change JWT Secret**: Update `jwt.secret` with strong random value
2. **HTTPS Only**: Configure SSL certificates
3. **CORS Whitelist**: Restrict to specific domains
4. **Rate Limiting**: Implement request throttling
5. **Database**: Replace in-memory user store with database
6. **MFA Integration**: Connect real MFA provider
7. **Logging**: Redirect to secure log aggregation service
8. **Monitoring**: Setup alerting for security events

### Best Practices
- Rotate JWT secrets regularly
- Monitor failed login attempts
- Audit all policy violations
- Test attack scenarios regularly
- Keep dependencies updated
- Use WAF in front of application
- Implement DDoS protection

---

## Support & Documentation

- **Full Architecture Doc**: See ARCHITECTURE.md
- **API Spec**: See API_SPECIFICATION.md
- **Configuration Guide**: See CONFIG_GUIDE.md
- **Demo Script**: See DEMO_SCRIPT.md

---

## License

Proprietary - ZeroTrust Enterprise Security Framework
© 2024 All Rights Reserved

---

## Version History

### v1.0.0 (Current)
- Initial release
- Core Zero-Trust framework
- Micro-segmentation
- Risk engine
- Real-time monitoring
- Attack simulation
- Enterprise UI

---

**Last Updated**: January 2024
**Maintained By**: Security Architecture Team
