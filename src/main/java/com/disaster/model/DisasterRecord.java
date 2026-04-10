package com.disaster.model;
import java.time.LocalDateTime;
public class DisasterRecord {
    private Integer id;
    private String type;
    private double confidence;
    private String severity;
    private LocalDateTime timestamp;
    public DisasterRecord() {
    }
    public DisasterRecord(String type, double confidence, String severity) {
        this.type = type;
        this.confidence = confidence;
        this.severity = severity;
    }
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public double getConfidence() {
        return confidence;
    }
    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
    public String getSeverity() {
        return severity;
    }
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}



