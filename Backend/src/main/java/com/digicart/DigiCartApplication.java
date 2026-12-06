package com.digicart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DigiCartApplication {
    public static void main(String[] args) {
        SpringApplication.run(DigiCartApplication.class, args);
    }
}
