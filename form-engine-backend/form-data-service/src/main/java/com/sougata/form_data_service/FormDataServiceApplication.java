package com.sougata.form_data_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableFeignClients
@EnableAsync
@EnableCaching
@EnableMethodSecurity
public class FormDataServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FormDataServiceApplication.class, args);
    }

}
