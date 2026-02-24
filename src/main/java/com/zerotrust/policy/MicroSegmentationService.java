package com.zerotrust.policy;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MicroSegmentationService {

    private final Map<String, Set<String>> accessMatrix = new HashMap<>();

    public MicroSegmentationService() {
        initializeAccessMatrix();
    }

    private void initializeAccessMatrix() {
        // Define access matrix: role -> accessible zones
        
        accessMatrix.put("student", new HashSet<>(Arrays.asList(
            "STUDENT_ZONE"
        )));

        accessMatrix.put("faculty", new HashSet<>(Arrays.asList(
            "STUDENT_ZONE",
            "FACULTY_ZONE"
        )));

        accessMatrix.put("finance", new HashSet<>(Arrays.asList(
            "FINANCE_ZONE",
            "INTERNAL_API_ZONE"
        )));

        accessMatrix.put("admin", new HashSet<>(Arrays.asList(
            "STUDENT_ZONE",
            "FACULTY_ZONE",
            "ADMIN_ZONE",
            "FINANCE_ZONE",
            "INTERNAL_API_ZONE"
        )));
    }

    public boolean canAccessZone(String role, String zone) {
        Set<String> allowedZones = accessMatrix.get(role.toLowerCase());
        return allowedZones != null && allowedZones.contains(zone);
    }

    public Set<String> getAccessibleZones(String role) {
        return new HashSet<>(accessMatrix.getOrDefault(role.toLowerCase(), new HashSet<>()));
    }

    public Map<String, Set<String>> getAccessMatrix() {
        return new HashMap<>(accessMatrix);
    }

    public List<ZoneInfo> getAllZones() {
        return Arrays.asList(
            new ZoneInfo("STUDENT_ZONE", "Student Portal", "#FF6B6B", "Low sensitivity"),
            new ZoneInfo("FACULTY_ZONE", "Faculty Dashboard", "#4ECDC4", "Medium sensitivity"),
            new ZoneInfo("ADMIN_ZONE", "Admin Panel", "#FFD93D", "High sensitivity"),
            new ZoneInfo("FINANCE_ZONE", "Finance System", "#FF8C42", "Critical sensitivity"),
            new ZoneInfo("INTERNAL_API_ZONE", "Internal APIs", "#6C5CE7", "Restricted")
        );
    }

    public static class ZoneInfo {
        public String id;
        public String name;
        public String color;
        public String sensitivity;

        public ZoneInfo(String id, String name, String color, String sensitivity) {
            this.id = id;
            this.name = name;
            this.color = color;
            this.sensitivity = sensitivity;
        }
    }
}
