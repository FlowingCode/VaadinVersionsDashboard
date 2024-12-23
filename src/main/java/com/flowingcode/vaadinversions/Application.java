package com.flowingcode.vaadinversions;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@SpringBootApplication
@ServletComponentScan
public class Application {

  @Autowired
  @SuppressWarnings("unused")
  private SystemConfiguration configuration;

  public static void main(String[] args) {
    SpringApplication.run(Application.class, args);
  }

}
