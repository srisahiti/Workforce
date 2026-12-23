package com.workforce.workforce_platform.service;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class MLPredictionService {

    private final RestTemplate restTemplate;

    public MLPredictionService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        restTemplate = new RestTemplate(factory);
    }

    // Returns null if the ML service is down, too slow or sends a bad answer
    public Map<?, ?> predict(int experience, double performanceScore, int java, int python,
                             int sql, int react, int aws, String projectType, double skillMatch) {
        Map<String, Object> request = new HashMap<>();
        request.put("experience", experience);
        request.put("performanceScore", performanceScore);
        request.put("java", java);
        request.put("python", python);
        request.put("sql", sql);
        request.put("react", react);
        request.put("aws", aws);
        request.put("projectType", projectType);
        request.put("skillMatch", skillMatch);
        try {
            Map<?, ?> result = restTemplate.postForObject(
                    "https://workforce-ml.onrender.com/predict", request, Map.class);
            return result != null && result.get("probability") instanceof Number ? result : null;
        } catch (Exception e) {
            return null;
        }
    }
}