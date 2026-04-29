package org.example.placement;


// ============================================================
//  PredictionService.java
//  Calls the Python Flask ML API (http://localhost:5000/predict)
//  instead of using hard-coded weights.
//
//  Usage in StudentService:
//    Double probability = predictionService.predict(request);
//
//  No extra Maven dependency needed — uses Java's built-in
//  HttpClient (Java 11+).
// ============================================================

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class PredictionService {

    private static final String FLASK_URL = "http://localhost:5000/predict";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public PredictionService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Calls the Python Flask API and returns placement probability (0–100).
     * Falls back to -1.0 if Flask is not reachable.
     */
    public double predict(StudentRequest req) {
        try {
            // Build request body
            Map<String, Object> body = new HashMap<>();
            body.put("cgpa",             req.getCgpa());
            body.put("internships",      req.getInternships());
            body.put("projects",         req.getProjects());
            body.put("branch",           req.getBranch());
            body.put("hasBacklogs",      req.getHasBacklogs());
            body.put("codingTestScore",  req.getCodingTestScore());   // null if not taken
            body.put("englishTestScore", req.getEnglishTestScore());  // null if not taken

            String json = objectMapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(FLASK_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                Map<?, ?> result = objectMapper.readValue(response.body(), Map.class);
                Object prob = result.get("probability");
                if (prob instanceof Number) {
                    return ((Number) prob).doubleValue();
                }
            }

        } catch (Exception e) {
            System.err.println("[PredictionService] Flask API unreachable: " + e.getMessage());
            System.err.println("[PredictionService] Using fallback probability = -1");
        }

        return -1.0;   // sentinel: Flask was not reachable
    }

    /**
     * Check if Flask ML API is up.
     */
    public boolean isFlaskAvailable() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:5000/health"))
                    .GET().timeout(Duration.ofSeconds(3)).build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }
}
