package com.disaster.service;
import com.disaster.dto.DisasterDtos;
import com.disaster.entity.Disaster;
import com.disaster.entity.Solution;
import com.disaster.ml.DisasterModel;
import com.disaster.repository.DisasterRepository;
import com.disaster.repository.SolutionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
@Service
public class DisasterService {
    private final DisasterModel disasterModel;
    private final DisasterRepository disasterRepository;
    private final SolutionRepository solutionRepository;
    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public DisasterService(DisasterModel disasterModel,
                           DisasterRepository disasterRepository,
                           SolutionRepository solutionRepository) {
        this.disasterModel = disasterModel;
        this.disasterRepository = disasterRepository;
        this.solutionRepository = solutionRepository;
    }
    public DisasterDtos.PredictResponse predict(DisasterDtos.PredictRequest req) {
        DisasterDtos.PredictResponse resp = new DisasterDtos.PredictResponse();
        try {
            DisasterModel.PredictionResult pr = disasterModel.predict(
                    req.temperature,
                    req.humidity,
                    req.rainfall,
                    req.windSpeed,
                    req.waterLevel,
                    req.seismicActivity,
                    req.soilMoisture
            );
            resp.success = true;
            resp.message = "OK";
            resp.disasterType = pr.getDisasterType();
            resp.confidence = pr.getConfidence();
            resp.severity = pr.getSeverity();
            Disaster d = new Disaster();
            d.setType(resp.disasterType);
            d.setConfidence(resp.confidence);
            d.setSeverity(resp.severity);
            d.setTimestamp(LocalDateTime.now());
            disasterRepository.save(d);
        } catch (Exception e) {
            resp.success = false;
            resp.message = e.getMessage() != null ? e.getMessage() : "Prediction failed.";
        }
        return resp;
    }

    public DisasterDtos.HistoryResponse history() {
        DisasterDtos.HistoryResponse out = new DisasterDtos.HistoryResponse();
        out.success = true;
        out.items = new ArrayList<>();
        List<Disaster> list = disasterRepository.findTop100ByOrderByTimestampDesc();
        for (Disaster d : list) {
            DisasterDtos.HistoryItem h = new DisasterDtos.HistoryItem();
            h.type = d.getType();
            h.confidence = d.getConfidence();
            h.severity = d.getSeverity();
            h.timestamp = d.getTimestamp() != null
                    ? d.getTimestamp().format(TS_FMT)
                    : "";
            out.items.add(h);
        }
        return out;
    }
    public DisasterDtos.AlertsResponse liveAlerts() {
        DisasterDtos.AlertsResponse out = new DisasterDtos.AlertsResponse();
        out.success = true;
        out.items = new ArrayList<>();
        List<Disaster> list = disasterRepository.findTop20ByOrderByTimestampDesc();
        for (Disaster d : list) {
            if ("High".equalsIgnoreCase(d.getSeverity())
                    || "Critical".equalsIgnoreCase(d.getSeverity())) {

                DisasterDtos.AlertItem a = new DisasterDtos.AlertItem();
                a.type = d.getType();
                a.confidence = d.getConfidence();
                a.severity = d.getSeverity();
                a.timestamp = d.getTimestamp() != null
                        ? d.getTimestamp().format(TS_FMT)
                        : "";

                out.items.add(a);
            }
        }
        return out;
    }
    public DisasterDtos.SolutionsResponse solutions() {
        DisasterDtos.SolutionsResponse out = new DisasterDtos.SolutionsResponse();
        out.success = true;
        out.items = new ArrayList<>();
        List<Solution> list = solutionRepository.findAll();
        for (Solution sol : list) {
            DisasterDtos.SolutionItem s = new DisasterDtos.SolutionItem();
            s.disasterType = sol.getDisasterType();
            s.solutionText = sol.getSolutionText();
            out.items.add(s);
        }
        return out;
    }
}

