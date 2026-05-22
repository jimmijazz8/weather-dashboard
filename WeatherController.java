package com.fcc.weather.controller;

import com.fcc.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    // View Raw Fresno JSON
    @GetMapping(value = "/api/fresno", produces = "application/json")
    @ResponseBody
    public String rawFresno() {
        return weatherService.getRawNwsData("https://api.weather.gov/points/36.7378,-119.7871");
    }

    // View Raw New York JSON
    @GetMapping(value = "/api/newyork", produces = "application/json")
    @ResponseBody
    public String rawNewYork() {
        return weatherService.getRawNwsData("https://api.weather.gov/points/40.7128,-74.0060");
    }

    // View Raw London JSON (Bonus)
    @GetMapping(value = "/api/london", produces = "application/json")
    @ResponseBody
    public String rawLondon() {
        return weatherService.getLondonRawData();
    }

    // Main Web Dashboard Route
    @GetMapping("/")
    public String viewDashboard(Model model) {
        String fresnoJson = weatherService.getNwsForecast("36.7378,-119.7871");
        String nyJson = weatherService.getNwsForecast("40.7128,-74.0060");
        String londonJson = weatherService.getLondonRawData();

        // Extract values via text stream scanning parsing engine patterns
        model.addAttribute("fresnoTemp", parseJsonValue(fresnoJson, "temperature"));
        model.addAttribute("fresnoDesc", parseJsonValue(fresnoJson, "shortForecast"));
        
        model.addAttribute("nyTemp", parseJsonValue(nyJson, "temperature"));
        model.addAttribute("nyDesc", parseJsonValue(nyJson, "shortForecast"));

        model.addAttribute("londonTemp", parseJsonValue(londonJson, "temperature_2m"));
        model.addAttribute("londonHumidity", parseJsonValue(londonJson, "relative_humidity_2m"));

        return "index";
    }

    private String parseJsonValue(String json, String key) {
        try {
            Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*([^,}\\s]+)");
            Matcher matcher = pattern.matcher(json);
            if (matcher.find()) {
                return matcher.group(1).replace("\"", "");
            }
            Pattern textPattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
            Matcher textMatcher = textPattern.matcher(json);
            if (textMatcher.find()) {
                return textMatcher.group(1);
            }
        } catch (Exception e) {
            return "N/A";
        }
        return "N/A";
    }
}