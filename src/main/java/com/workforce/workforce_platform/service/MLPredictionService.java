package com.workforce.workforce_platform.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class MLPredictionService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> predict(
            int experience,
            double performanceScore,
            int java,
            int python,
            int sql,
            int react,
            int aws,
            String projectType,
            double skillMatch) {

        String url = "https://workforce-ml.onrender.com/predict";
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

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(
                        url,
                        entity,
                        Map.class
                );

        return response.getBody();
    }
}