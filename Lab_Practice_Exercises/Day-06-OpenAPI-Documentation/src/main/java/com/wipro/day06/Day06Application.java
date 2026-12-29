package com.wipro.day06;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Day06Application {
    public static void main(String[] args) {
        SpringApplication.run(Day06Application.class, args);
    }

    @Bean
    public OpenAPI studentOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Student Management REST API")
                .version("1.0.0")
                .description("Wipro TalentNext Day 06 – OpenAPI / Swagger UI documentation demo")
                .contact(new Contact().name("WTN Phase 2 Lab").email("lab@wipro-practice.local")));
    }
}
