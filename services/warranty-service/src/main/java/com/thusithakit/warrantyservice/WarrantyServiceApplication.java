package com.thusithakit.warrantyservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WarrantyServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(WarrantyServiceApplication.class, args);
  }

}
