package com.disaster.config;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
@Component
public class DataInitializer {
    private final JdbcTemplate jdbcTemplate;
    public DataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    @PostConstruct
    public void seedSolutions() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM solutions", Integer.class);
        if (count != null && count == 0) {
            jdbcTemplate.update(
                    "INSERT INTO solutions (disaster_type, solution_text) VALUES (?, ?)",
                    "Flood", "Move to higher ground. Avoid walking or driving through flood waters. Follow evacuation orders.");
            jdbcTemplate.update(
                    "INSERT INTO solutions (disaster_type, solution_text) VALUES (?, ?)",
                    "Cyclone", "Secure loose objects. Stay indoors away from windows. Stock emergency supplies.");
            jdbcTemplate.update(
                    "INSERT INTO solutions (disaster_type, solution_text) VALUES (?, ?)",
                    "Earthquake", "Drop, Cover, Hold On. After shaking stops, evacuate if structure is unsafe.");
            jdbcTemplate.update(
                    "INSERT INTO solutions (disaster_type, solution_text) VALUES (?, ?)",
                    "Storm", "Stay indoors. Unplug electronics. Avoid trees and metal objects outdoors.");
            jdbcTemplate.update(
                    "INSERT INTO solutions (disaster_type, solution_text) VALUES (?, ?)",
                    "None", "No immediate action required. Continue monitoring official weather alerts.");
        }
    }
}
