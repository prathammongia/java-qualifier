package com.bfh.service;
import com.bfh.api.FinalQueryRequest;
import com.bfh.api.GenerateWebhookRequest;
import com.bfh.api.GenerateWebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
@Service
public class FlowService {
  private final RestTemplate http = new RestTemplate();
  @Value("${bfh.name}")  private String name;
  @Value("${bfh.regNo}") private String regNo;
  @Value("${bfh.email}") private String email;
  @Value("${bfh.generate.url}") private String generateUrl;
  @Value("${bfh.submit.url}")   private String submitUrl;
  public void execute() {
    try {
      // Step 1: generate webhook + token
      var genReq = new GenerateWebhookRequest(name, regNo, email);
      HttpHeaders genHeaders = new HttpHeaders();
      genHeaders.setContentType(MediaType.APPLICATION_JSON);
      var genEntity = new HttpEntity<>(genReq, genHeaders);
      ResponseEntity<GenerateWebhookResponse> genResp =
          http.postForEntity(generateUrl, genEntity, GenerateWebhookResponse.class);
      if (!genResp.getStatusCode().is2xxSuccessful() || genResp.getBody() == null)
        throw new RuntimeException("Generate webhook failed: " + genResp.getStatusCode());
      String webhookUrl = genResp.getBody().resolvedWebhookUrl();
      String accessToken = genResp.getBody().accessToken;
      System.out.println("Webhook URL: " + webhookUrl);
      System.out.println("Access Token received.");
      // Choose SQL by last two digits (Odd -> Q1, Even -> Q2)
      int lastTwo = parseLastTwoDigits(regNo);
      boolean isOdd = (lastTwo % 2) == 1;
      String sqlPath = isOdd ? "sql/solution_q1.sql" : "sql/solution_q2.sql";
      String finalSql = StreamUtils.copyToString(
          new ClassPathResource(sqlPath).getInputStream(),
          StandardCharsets.UTF_8
      ).trim();
      if (finalSql.isEmpty()) throw new RuntimeException("Final SQL empty in " + sqlPath);
      // Step 3: submit with Authorization header = token
      HttpHeaders subHeaders = new HttpHeaders();
      subHeaders.setContentType(MediaType.APPLICATION_JSON);
      subHeaders.set("Authorization", accessToken); // per sheet: raw token
      var submitBody = new FinalQueryRequest(finalSql);
      var subEntity = new HttpEntity<>(submitBody, subHeaders);
      ResponseEntity<String> submitResp = http.postForEntity(submitUrl, subEntity, String.class);
      System.out.println("Submit status: " + submitResp.getStatusCode());
      System.out.println("Submit body: " + submitResp.getBody());
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
  private int parseLastTwoDigits(String regNo) {
    String digits = regNo.replaceAll("\\D+", "");
    if (digits.length() >= 2) return Integer.parseInt(digits.substring(digits.length() - 2));
    if (digits.length() == 1) return Integer.parseInt(digits);
    throw new IllegalArgumentException("regNo has no digits: " + regNo);
  }
}