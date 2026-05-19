package com.danirepos.creditrequest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class CreditRequestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditRequestApiApplication.class, args);
    }
}
