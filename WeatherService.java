package com.fcc.weather.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String userAgent = "FCC-Student-App (contact@fcc-student.edu)";

    private HttpEntity<String> createHeadersEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", userAgent);
        return new HttpEntity<>(headers);
    }

    // Task A: Fetches the raw JSON mapping endpoints
    public String getRawNwsData(String endpointUrl) {
        ResponseEntity<String> response = restTemplate.exchange(
                endpointUrl, HttpMethod.GET, createHeadersEntity(), String.class);
        return response.getBody();
    }

    // Helper method to resolve grid points and extract the human-readable string data
    public String getNwsForecast(String latLonPath) {
        try {
            String pointUrl = "https://api.weather.gov/points/" + latLonPath;
            ResponseEntity<String> pointResponse = restTemplate.exchange(
                    pointUrl, HttpMethod.GET, createHeadersEntity(), String.class);
            
            String body = pointResponse.getBody();
            if (body != null && body.contains("\"forecast\": \"")) {
                String forecastUrl = body.split("\"forecast\": \"")[1].split("\"")[0];
                ResponseEntity<String> forecastResponse = restTemplate.exchange(
                        forecastUrl, HttpMethod.GET, createHeadersEntity(), String.class);
                return forecastResponse.getBody();
            }
        } catch (Exception e) {
            return "{\"error\": \"Could not retrieve NWS data: " + e.getMessage() + "\"}";
        }
        return "{}";
    }

    // 🌟 Bonus Task: Fetching London Weather via Open-Meteo
    public String getLondonRawData() {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=51.5074&longitude=-0.1278&current=temperature_2m,relative_humidity_2m&temperature_unit=fahrenheit";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        return response.getBody();
    }
}