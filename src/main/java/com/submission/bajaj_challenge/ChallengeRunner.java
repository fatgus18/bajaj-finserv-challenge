package com.submission.bajaj_challenge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class ChallengeRunner implements CommandLineRunner {

    private final String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE EXTRACT(DAY FROM p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1;";

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void run(String... args) {
        System.out.println("Starting the submission process...");

        Map<String, Object> webhookDetails = generateWebhook();
        if (webhookDetails.isEmpty()) {
            System.err.println("Halting process: Could not retrieve webhook details from the API.");
            return;
        }

        String webhookUrl = (String) webhookDetails.get("webhookURL");
        String accessToken = (String) webhookDetails.get("accessToken");
        
        System.out.println("Webhook details received. Submitting solution...");
        
        submitSolution(webhookUrl, accessToken);

        System.out.println("Process complete.");
    }

    private Map<String, Object> generateWebhook() {
        String apiUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        
        Map<String, String> payload = new HashMap<>();
        
        payload.put("name", "John Doe");
        payload.put("regNo", "REG12347");
        payload.put("email", "john.doe@example.com");

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, payload, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.err.println("An error occurred while generating the webhook: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    private void submitSolution(String url, String token) {
        if (url == null || token == null) {
            System.err.println("Cannot submit solution: URL or access token is missing.");
            return;
        }

        Map<String, String> payload = new HashMap<>();
        payload.put("finalQuery", this.finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            System.out.println("Submission Status: " + response.getStatusCode());
            System.out.println("Submission Response: " + response.getBody());
        } catch (Exception e) {
            System.err.println("An error occurred during solution submission: " + e.getMessage());
        }
    }
}