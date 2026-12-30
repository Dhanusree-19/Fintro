package com.example.fintro;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class FintroApplicationTests {

    @Test
    void applicationEntryPointIsMarkedForSpringBoot() {
        assertNotNull(FintroApplication.class.getAnnotation(SpringBootApplication.class));
    }
}
