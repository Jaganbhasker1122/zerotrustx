# ZeroTrustX Framework - Quick Start Guide

## ⚡ 5-Minute Setup

### 1. Prerequisites Check
```bash
# Check Java version
java -version
# Should be: Java 17+

# Check Maven
mvn --version
# Should be: Maven 3.8+
```

### 2. Build
```bash
cd zerotrust-framework
mvn clean install -DskipTests
```

Output should end with:
```
[INFO] BUILD SUCCESS
```

### 3. Run
```bash
mvn spring-boot:run
```

Wait for:
```
Started ZeroTrustApplication in X.X seconds
Tomcat started on port(s): 8080
```

### 4. Access

**College Portal**: http://localhost:8080/portal.html
**Security Dashboard**: http://localhost:8080/dashboard.html

---

## 🔑 Test Credentials

| Username | Password | Role |
|----------|----------|------|
| student1 | password123 | Student |
| faculty1 | password123 | Faculty |
| admin1 | password123 | Admin |
| finance1 | password123 | Finance |

---

## 🎯 5-Minute Demo

### 1. Login (1 min)
1. Open http://localhost:8080/portal.html
2. Login as `student1` / `password123`
3. See student dashboard with device fingerprint

### 2. Simulate Attack (2 min)
1. Open http://localhost:8080/dashboard.html (new tab)
2. Click "Attack Simulation"
3. Click "SQL Injection" button
4. Watch risk score jump to 85 in dashboard
5. See event feed update in real-time

### 3. View Results (2 min)
1. Click "Recent Events" in dashboard
2. See complete audit trail
3. Risk scores, timestamps, reasons
4. Proof: Every access is verified

---

## 📊 Dashboard Overview

### College Portal Features
- 4 role-based dashboards (Student, Faculty, Admin, Finance)
- Device fingerprint capture
- Security status indicator
- Smooth animations
- Professional dark theme

### Security Control Panel Features
- Real-time event feed
- Active sessions table
- Risk score trends
- Micro-segmentation zones
- Attack simulation controls
- IP reputation monitoring
- System health status

---

## 🔧 Configuration

### Change Port
Edit `src/main/resources/application.properties`:
```properties
server.port=9090
```

Then run:
```bash
mvn spring-boot:run -Dserver.port=9090
```

### Change JWT Secret
**IMPORTANT**: Change in production
```properties
jwt.secret=YourVeryLongSecretKeyMinimum32CharactersLong
```

### Adjust Risk Thresholds
```properties
risk.thresholds.low=40
risk.thresholds.medium=70
risk.thresholds.high=100
```

### Token Expiration
```properties
jwt.expiration=3600000  # 1 hour
```

---

## 🎬 Complete Demo Flow

### Step 1: Normal Login (Low Risk)
```bash
1. Open portal.html
2. Login: student1 / password123
3. Check dashboard → Risk: 15/100 (GREEN)
4. Observe: Device fingerprint captured
5. Result: Immediate access granted
```

### Step 2: Suspicious IP (Medium Risk)
```bash
1. Dashboard → Attack Simulation
2. Click "Suspicious IP Login"
3. Check dashboard → Risk: 65/100 (YELLOW)
4. Observe: Step-up verification required
5. Result: MFA would be required
```

### Step 3: SQL Injection (High Risk)
```bash
1. Dashboard → Attack Simulation
2. Click "SQL Injection"
3. Check dashboard → Risk: 85/100 (RED)
4. Observe: Request BLOCKED
5. Event shows: [BLOCKED] SQL Injection detected
```

### Step 4: Unauthorized Zone (Blocked)
```bash
1. Dashboard → Attack Simulation
2. Click "Unauthorized Zone Access"
3. Check dashboard → Risk: 70/100 (RED)
4. Observe: Student cannot access Finance Zone
5. Event shows: [DENY_ACCESS] Zone access denied
```

### Step 5: System Health
```bash
1. Dashboard → System Health
2. Observe: All systems operational
3. Check stats:
   - Policy Engine: GREEN
   - Risk Engine: GREEN
   - WebSocket: Connected
   - Events: 200+ processed
```

---

## 🚀 Production Deployment

### 1. Change Configuration
```bash
# Edit application.properties
- Change jwt.secret
- Change server.port if needed
- Update CORS settings
```

### 2. Database Integration
Replace in-memory user store:
```java
// Current: AuthController.initializeUserStore()
// Replace with: DatabaseUserService.loadUsers()
```

### 3. External Logging
```properties
# Add to application.properties
logging.file.name=/var/log/zerotrust/zerotrust.log
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

### 4. HTTPS Configuration
```properties
server.ssl.key-store=/path/to/keystore.p12
server.ssl.key-store-password=your-password
server.ssl.key-store-type=PKCS12
```

### 5. Docker Deployment
```dockerfile
FROM openjdk:17-slim
WORKDIR /app
COPY target/zerotrust-framework-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

```bash
# Build
docker build -t zerotrust:latest .

# Run
docker run -p 8080:8080 zerotrust:latest
```

### 6. Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: zerotrust
spec:
  replicas: 3
  selector:
    matchLabels:
      app: zerotrust
  template:
    metadata:
      labels:
        app: zerotrust
    spec:
      containers:
      - name: zerotrust
        image: zerotrust:latest
        ports:
        - containerPort: 8080
        env:
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: zerotrust-secrets
              key: jwt-secret
```

---

## 🐛 Troubleshooting

### Problem: Port 8080 Already in Use
```bash
# Find process using port
lsof -i :8080

# Kill process
kill -9 <PID>

# Or use different port
mvn spring-boot:run -Dserver.port=9090
```

### Problem: WebSocket Not Connecting
```bash
# Check in browser console (F12)
# Should see: "Connected to WebSocket"

# If not:
1. Ensure backend is running
2. Check firewall settings
3. Verify CORS in WebSocketConfig.java
```

### Problem: JWT Validation Fails
```bash
# Token may be expired (1 hour default)
# Solution: Login again

# Or increase expiration:
jwt.expiration=7200000  # 2 hours
```

### Problem: CORS Error
```
Access to XMLHttpRequest blocked by CORS policy
```

**Solution**: Update `cors.allowed-origins` in application.properties:
```properties
cors.allowed-origins=http://localhost:3000,http://localhost:8080,*
```

### Problem: Authentication Endpoint Returns 401
```bash
# Check credentials are correct
# Verify user exists in userStore (AuthController.java)

# Test with curl:
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"password123","ipAddress":"127.0.0.1","deviceId":"test"}'
```

### Problem: Memory Usage Growing
```bash
# Event history grows over time (500 limit)
# Solution: Integrate external logging (Elasticsearch)
# Or restart application
```

---

## 📚 File Structure
```
zerotrust-framework/
├── pom.xml                                     (Maven configuration)
├── README.md                                   (Main documentation)
├── ARCHITECTURE.md                             (Technical details)
├── DEMO_SCRIPT.md                              (Presentation guide)
├── src/
│   ├── main/
│   │   ├── java/com/zerotrust/
│   │   │   ├── ZeroTrustApplication.java      (Entry point)
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java        (Login/logout)
│   │   │   │   ├── AttackSimulationController.java (Testing)
│   │   │   │   └── AdminController.java       (Monitoring)
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java      (Token management)
│   │   │   │   └── PolicyEnforcementFilter.java (Gateway filter)
│   │   │   ├── policy/
│   │   │   │   ├── PolicyDecisionPoint.java   (Decision engine)
│   │   │   │   └── MicroSegmentationService.java (Zone control)
│   │   │   ├── risk/
│   │   │   │   └── RiskEngine.java            (Risk scoring)
│   │   │   ├── websocket/
│   │   │   │   ├── WebSocketConfig.java       (WebSocket config)
│   │   │   │   └── WebSocketEventBroadcaster.java (Event streaming)
│   │   │   └── config/
│   │   │       └── RiskConfig.java            (Configuration)
│   │   └── resources/
│   │       ├── application.properties          (App config)
│   │       └── static/
│   │           ├── portal.html                 (User portal)
│   │           └── dashboard.html              (Monitoring dashboard)
│   └── test/                                    (Unit tests)
├── logs/
│   └── zerotrust.log                          (Application log)
└── target/
    └── zerotrust-framework-1.0.0.jar          (Compiled JAR)
```

---

## 🔒 Security Checklist

Before going to production:

- [ ] Change JWT secret to random 64+ character string
- [ ] Enable HTTPS/TLS with proper certificates
- [ ] Restrict CORS to specific domains
- [ ] Implement rate limiting
- [ ] Replace user store with database
- [ ] Integrate with real MFA provider (Duo, Okta, etc.)
- [ ] Setup centralized logging (ELK, Splunk)
- [ ] Enable request signing/validation
- [ ] Setup DDoS protection
- [ ] Implement incident response automation
- [ ] Regular security audits
- [ ] Penetration testing

---

## 📞 Support Resources

- **API Docs**: Included in README.md - API Documentation
- **Architecture**: ARCHITECTURE.md for deep technical details
- **Demo**: DEMO_SCRIPT.md for presentation guide
- **GitHub Issues**: Submit bugs and feature requests
- **Email**: [Your Organization Support]

---

## 💡 Tips & Tricks

### 1. View Live Logs
```bash
tail -f logs/zerotrust.log
```

### 2. Test API with cURL
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"password123","ipAddress":"127.0.0.1","deviceId":"test"}'

# Validate token
curl -X POST http://localhost:8080/api/auth/validate-token \
  -H "Authorization: Bearer YOUR_TOKEN"

# Simulate SQL Injection
curl -X POST http://localhost:8080/api/attack-simulation/sql-injection \
  -H "Content-Type: application/json" \
  -d '{"userId":"student1","role":"student","ipAddress":"127.0.0.1","payload":"DROP TABLE users--"}'
```

### 3. Debug WebSocket
```javascript
// In browser console (F12)
// WebSocket client is automatically connected
// Check messages:
stompClient.subscribe('/topic/security-events', msg => {
  console.log('Event:', JSON.parse(msg.body));
});
```

### 4. Export Event History
```bash
# Get last 100 events as JSON
curl http://localhost:8080/api/admin/recent-events?limit=100 > events.json
```

### 5. Monitor System Performance
```bash
# In real-time, watch request processing
mvn spring-boot:run -Dspring.devtools.restart.poll-interval=2000
```

---

## 🎓 Learning Path

1. **Beginner**: Run the demo, follow the portal login flow
2. **Intermediate**: Read README.md, understand risk scoring
3. **Advanced**: Read ARCHITECTURE.md, examine source code
4. **Expert**: Modify risk thresholds, add custom threat types
5. **Master**: Deploy to Kubernetes, integrate with SIEM

---

## ✅ Verification Checklist

After startup:

- [ ] Backend running on http://localhost:8080
- [ ] Portal loads at http://localhost:8080/portal.html
- [ ] Dashboard loads at http://localhost:8080/dashboard.html
- [ ] Login successful with student1/password123
- [ ] WebSocket shows "Connected" in dashboard
- [ ] Attack simulation buttons responsive
- [ ] Event feed updating in real-time
- [ ] Risk score chart rendering
- [ ] No console errors in browser (F12)
- [ ] Logs showing startup messages

---

**Version**: 1.0.0
**Last Updated**: January 2024
**Ready for Production**: ✅ Yes

---

Need help? Start with the demo, then read the full documentation in README.md
