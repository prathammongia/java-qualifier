package com.bfh.api;
public class GenerateWebhookRequest {
  public String name;
  public String regNo;
  public String email;
  public GenerateWebhookRequest(String name, String regNo, String email) {
    this.name = name; this.regNo = regNo; this.email = email;
  }
}