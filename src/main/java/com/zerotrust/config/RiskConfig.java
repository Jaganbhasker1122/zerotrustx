package com.zerotrust.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "risk")
public class RiskConfig {
    
    private ThresholdConfig thresholds = new ThresholdConfig();
    private WeightConfig weights = new WeightConfig();
    private SensitivityConfig sensitivity = new SensitivityConfig();

    public ThresholdConfig getThresholds() {
        return thresholds;
    }

    public WeightConfig getWeights() {
        return weights;
    }

    public SensitivityConfig getSensitivity() {
        return sensitivity;
    }

    public static class ThresholdConfig {
        private int low = 40;
        private int medium = 70;
        private int high = 100;

        public int getLow() { return low; }
        public void setLow(int low) { this.low = low; }
        
        public int getMedium() { return medium; }
        public void setMedium(int medium) { this.medium = medium; }
        
        public int getHigh() { return high; }
        public void setHigh(int high) { this.high = high; }
    }

    public static class WeightConfig {
        private double threat = 0.4;
        private double behavior = 0.25;
        private double context = 0.2;

        public double getThreat() { return threat; }
        public void setThreat(double threat) { this.threat = threat; }
        
        public double getBehavior() { return behavior; }
        public void setBehavior(double behavior) { this.behavior = behavior; }
        
        public double getContext() { return context; }
        public void setContext(double context) { this.context = context; }
    }

    public static class SensitivityConfig {
        private double student = 1.0;
        private double faculty = 1.2;
        private double finance = 1.4;
        private double admin = 1.5;

        public double getStudent() { return student; }
        public void setStudent(double student) { this.student = student; }
        
        public double getFaculty() { return faculty; }
        public void setFaculty(double faculty) { this.faculty = faculty; }
        
        public double getFinance() { return finance; }
        public void setFinance(double finance) { this.finance = finance; }
        
        public double getAdmin() { return admin; }
        public void setAdmin(double admin) { this.admin = admin; }
    }
}
