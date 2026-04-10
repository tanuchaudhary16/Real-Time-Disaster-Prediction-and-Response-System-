package com.disaster.dto;
import java.util.List;
public final class DisasterDtos {
    private DisasterDtos() {
    }
    public static class PredictRequest {
        public double temperature;
        public double humidity;
        public double rainfall;
        public double windSpeed;
        public double waterLevel;
        public double seismicActivity;
        public double soilMoisture;
    }
    public static class PredictResponse {
        public boolean success;
        public String message;
        public String disasterType;
        public double confidence;
        public String severity;
    }
    public static class HistoryItem {
        public String type;
        public double confidence;
        public String severity;
        public String timestamp;
        public String getType() {
            return type;
        }

        public double getConfidence() {
            return confidence;
        }
        public String getSeverity() {
            return severity;
        }
        public String getTimestamp() {
            return timestamp;
        }
    }
    public static class HistoryResponse {
        public boolean success;
        public List<HistoryItem> items;
    }
    public static class SolutionItem {
        public String disasterType;
        public String solutionText;
        public String getDisasterType() {
            return disasterType;
        }
        public String getSolutionText() {
            return solutionText;
        }
    }
    public static class SolutionsResponse {
        public boolean success;
        public List<SolutionItem> items;
    }

    public static class AlertItem {
        public String type;
        public double confidence;
        public String severity;
        public String timestamp;
        public String getType() {
            return type;
        }
        public double getConfidence() {
            return confidence;
        }
        public String getSeverity() {
            return severity;
        }
        public String getTimestamp() {
            return timestamp;
        }
    }
    public static class AlertsResponse {
        public boolean success;
        public List<AlertItem> items;
    }
}


