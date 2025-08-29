package com.bfh.api;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
@JsonIgnoreProperties(ignoreUnknown = true)
public class GenerateWebhookResponse {
  @JsonProperty("webhook") public String webhook;
  @JsonProperty("webhookUrl") public String webhookUrl;
  @JsonProperty("accessToken") public String accessToken;
  public String resolvedWebhookUrl() { return webhook != null ? webhook : webhookUrl; }
}