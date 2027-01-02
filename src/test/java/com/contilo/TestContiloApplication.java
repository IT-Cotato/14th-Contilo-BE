package com.contilo;

import org.springframework.boot.SpringApplication;

public class TestContiloApplication {

    public static void main(String[] args) {
        SpringApplication.from(ContiloApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
