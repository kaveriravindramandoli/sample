package com.bajajfinserv.qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

@Component
public class startup implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        RestTemplate rest = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        // 🧩 Step 1: Generate webhook + token
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = Map.of(
                "name", "John Doe",
                "regNo", "REG12347",
                "email", "john@example.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = rest.postForEntity(url, request, String.class);
        System.out.println("✅ Step 1: Webhook generation request sent...");
        System.out.println("✅ Response Status: " + response.getStatusCode());
        System.out.println("✅ Response Body: " + response.getBody());

        JsonNode json = mapper.readTree(response.getBody());
        String webhook = json.get("webhook").asText();
        String accessToken = json.get("accessToken").asText();

        System.out.println("\n🔗 Webhook URL: " + webhook);
        System.out.println("🔑 Access Token: " + accessToken);

        // 🧩 Step 2: Send SQL query to webhook
        String finalSqlQuery = "SELECT * FROM EMPLOYEES;";

        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.setBearerAuth(accessToken.trim());

        Map<String, String> answerBody = Map.of("finalQuery", finalSqlQuery);
        HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerBody, submitHeaders);

        System.out.println("\n🚀 Step 2: Sending POST request to webhook...");
        System.out.println("🧠 Query: " + finalSqlQuery);
        System.out.println("🪶 Headers: " + submitHeaders);
        System.out.println("📦 Body: " + answerBody);

        try {
            ResponseEntity<String> submitResponse = rest.postForEntity(webhook, answerRequest, String.class);
            System.out.println("📤 Submission Status: " + submitResponse.getStatusCode());
            System.out.println("📤 Submission Body: " + submitResponse.getBody());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("❌ Error during webhook POST: " + e.getStatusCode());
            System.err.println("Response body: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("⚠ Unexpected error: " + e.getMessage());
        }
    }
}
