package com.project.keyword_detection.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String FLASK_URL = "http://localhost:5000/detect";


    public Map<String, Object> analyzeText(String text){
        try {
            Map<String, String> request = new HashMap<>();
            request.put("text", text);

            ResponseEntity<Map> response = restTemplate.postForEntity(FLASK_URL, request, Map.class);
            return response.getBody();
        }catch (Exception e){
            System.out.println("Flask-feil:" +e.getMessage());
            return null;
        }
    }
}
