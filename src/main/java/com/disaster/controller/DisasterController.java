package com.disaster.controller;

import com.disaster.dto.DisasterDtos;
import com.disaster.util.RestClient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DisasterController {

    private final RestClient restClient;

    public DisasterController(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Sends weather / sensor input to servlet; Weka model returns type, confidence, severity.
     */
    public void predict(TextField temperature, TextField humidity, TextField rainfall,
                        TextField windSpeed, TextField waterLevel, TextField seismic, TextField soil,
                        Label resultLabel, Runnable onHighSeverity) {
        resultLabel.setText("Predicting...");
        new Thread(() -> {
            try {
                DisasterDtos.PredictRequest req = new DisasterDtos.PredictRequest();
                req.temperature = Double.parseDouble(temperature.getText().trim());
                req.humidity = Double.parseDouble(humidity.getText().trim());
                req.rainfall = Double.parseDouble(rainfall.getText().trim());
                req.windSpeed = Double.parseDouble(windSpeed.getText().trim());
                req.waterLevel = Double.parseDouble(waterLevel.getText().trim());
                req.seismicActivity = Double.parseDouble(seismic.getText().trim());
                req.soilMoisture = Double.parseDouble(soil.getText().trim());

                DisasterDtos.PredictResponse resp = restClient.postPredict(req);
                Platform.runLater(() -> {
                    if (resp.success) {
                        resultLabel.setText(String.format("Type: %s | Confidence: %.1f%% | Severity: %s",
                                resp.disasterType, resp.confidence, resp.severity));
                        if ("Critical".equalsIgnoreCase(resp.severity) || "High".equalsIgnoreCase(resp.severity)) {
                            if (onHighSeverity != null) {
                                onHighSeverity.run();
                            }
                        }
                    } else {
                        resultLabel.setText(resp.message != null ? resp.message : "Prediction failed.");
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> resultLabel.setText("Error: " + ex.getMessage()));
            }
        }).start();
    }

    public void loadHistory(TableView<DisasterDtos.HistoryItem> table) {
        new Thread(() -> {
            try {
                DisasterDtos.HistoryResponse resp = restClient.getHistory();
                Platform.runLater(() -> {
                    if (resp.success && resp.items != null) {
                        ObservableList<DisasterDtos.HistoryItem> list = FXCollections.observableArrayList(resp.items);
                        table.setItems(list);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                });
            }
        }).start();
    }

    public void loadAlerts(TableView<DisasterDtos.AlertItem> table) {
        new Thread(() -> {
            try {
                DisasterDtos.AlertsResponse resp = restClient.getAlerts();
                Platform.runLater(() -> {
                    if (resp.success && resp.items != null) {
                        table.setItems(FXCollections.observableArrayList(resp.items));
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                });
            }
        }).start();
    }

    public void loadSolutions(TableView<DisasterDtos.SolutionItem> table) {
        new Thread(() -> {
            try {
                DisasterDtos.SolutionsResponse resp = restClient.getSolutions();
                Platform.runLater(() -> {
                    if (resp.success && resp.items != null) {
                        table.setItems(FXCollections.observableArrayList(resp.items));
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                });
            }
        }).start();
    }
}
