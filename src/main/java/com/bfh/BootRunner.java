package com.bfh;
import com.bfh.service.FlowService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Component
public class BootRunner implements CommandLineRunner {
  private final FlowService flowService;
  public BootRunner(FlowService flowService) { this.flowService = flowService; }
  @Override public void run(String... args) { flowService.execute(); }
}