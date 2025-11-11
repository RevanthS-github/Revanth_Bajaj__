package com.bfhl.webhook.runner;

import com.bfhl.webhook.model.WebhookRequest;
import com.bfhl.webhook.model.WebhookResponse;
import com.bfhl.webhook.model.SolutionRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class WebhookRunner implements CommandLineRunner {
    
    private static final String GENERATE_WEBHOOK_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String SUBMIT_SOLUTION_URL = 
        "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Starting BFHL Webhook Challenge ===");
        
        RestTemplate restTemplate = new RestTemplate();
        
        // Step 1: Generate webhook
        System.out.println("\nStep 1: Generating webhook...");
        WebhookRequest request = new WebhookRequest(
            "John Doe",
            "REG12347",  // Change this to your registration number
            "john@example.com"  // Change this to your email
        );
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<WebhookResponse> response = restTemplate.exchange(
            GENERATE_WEBHOOK_URL,
            HttpMethod.POST,
            entity,
            WebhookResponse.class
        );
        
        WebhookResponse webhookResponse = response.getBody();
        if (webhookResponse == null) {
            System.err.println("Failed to receive webhook response");
            return;
        }
        
        System.out.println("Webhook URL: " + webhookResponse.getWebhook());
        System.out.println("Access Token: " + webhookResponse.getAccessToken().substring(0, 20) + "...");
        
        // Step 2: Determine question based on regNo
        String regNo = request.getRegNo();
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));
        boolean isOdd = lastTwoDigits % 2 != 0;
        
        System.out.println("\nStep 2: Determining question...");
        System.out.println("Last two digits: " + lastTwoDigits);
        System.out.println("Question type: " + (isOdd ? "ODD (Question 1)" : "EVEN (Question 2)"));
        
        // Step 3: Get the SQL solution
        String sqlQuery = getSqlSolution(isOdd);
        System.out.println("\nStep 3: SQL Solution:");
        System.out.println(sqlQuery);
        
        // Step 4: Submit the solution
        System.out.println("\nStep 4: Submitting solution...");
        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.set("Authorization", webhookResponse.getAccessToken());
        
        SolutionRequest solution = new SolutionRequest(sqlQuery);
        HttpEntity<SolutionRequest> submitEntity = new HttpEntity<>(solution, submitHeaders);
        
        try {
            ResponseEntity<String> submitResponse = restTemplate.exchange(
                SUBMIT_SOLUTION_URL,
                HttpMethod.POST,
                submitEntity,
                String.class
            );
            
            System.out.println("Submission status: " + submitResponse.getStatusCode());
            System.out.println("Response: " + submitResponse.getBody());
            System.out.println("\n=== Challenge Completed Successfully! ===");
        } catch (Exception e) {
            System.err.println("Error submitting solution: " + e.getMessage());
        }
    }
    
    private String getSqlSolution(boolean isOdd) {
        if (isOdd) {
            // Question 1: Find highest salary not paid on 1st day of month
            // Output: SALARY, NAME, AGE, DEPARTMENT_NAME
            return "SELECT p.AMOUNT AS SALARY, " +
                   "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                   "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                   "d.DEPARTMENT_NAME " +
                   "FROM PAYMENTS p " +
                   "INNER JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                   "INNER JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                   "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                   "ORDER BY p.AMOUNT DESC " +
                   "LIMIT 1";
        } else {
            // Question 2: Add your SQL query for even registration numbers here
            return "SELECT * FROM table_name WHERE condition = 'value'";
        }
    }
}
