package com.donation.Oplus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OplusApplication {

    public static void main(String[] args) {
        SpringApplication.run(OplusApplication.class, args);
    }

}
