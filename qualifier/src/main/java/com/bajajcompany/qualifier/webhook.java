

        package com.bajajfinserv.qualifier1.service;

import org.springframework.http.*;
import org.springframework.stereotype.service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class Webhookservice {

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendQuery() {
        try {
            // Step 1: Generate webhook and access token
            String webhookGenUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            ResponseEntity<Map> webhookResponseEntity = restTemplate.postForEntity(webhookGenUrl, null, Map.class);
            if (webhookResponseEntity.getStatusCode() != HttpStatus.OK) {
                System.out.println("❌ Failed to generate webhook");
                return;
            }

            Map<String, String> webhookResponse = webhookResponseEntity.getBody();
            if (webhookResponse == null) {
                System.out.println("❌ Empty webhook response");
                return;
            }

            String webhookUrl = webhookResponse.get("webhook");
            String accessToken = webhookResponse.get("accessToken");

            System.out.println("🔗 Webhook URL: " + webhookUrl);
            System.out.println("🔑 Access Token: " + accessToken);

            // Step 2: Send POST request to webhook immediately
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + accessToken);

            Map<String, String> body = Map.of("finalQuery", "SELECT * FROM EMPLOYEES;");

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, entity, String.class);
            System.out.println("✅ POST Response: " + response.getStatusCode() + " " + response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

2️⃣ Call this service from your main application

In Qualifier1Application.java:

        package com.bajajfinserv.qualifier1;

import com.bajajfinserv.qualifier1.service.WebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.annotation.PostConstruct;

@SpringBootApplication
public class Qualifier1Application {

    @Autowired
    private WebhookService webhookService;

    public static void main(String[] args) {
        SpringApplication.run(Qualifier1Application.class, args);
    }

    // Runs automatically after Spring Boot starts
    @PostConstruct
    public void init() {
        webhookService.sendQuery();
    }
}
