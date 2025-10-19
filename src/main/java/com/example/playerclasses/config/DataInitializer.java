package com.example.playerclasses.config;

import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.exception.DataInitializationException;
import com.example.playerclasses.service.PlayerClassService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final PlayerClassService playerClassService;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) {
        if (!playerClassService.findAll().isEmpty()) {
            log.info("Player class data already exists, skipping initialization.");
            return;
        }

        log.info("Initializing player class data from JSON file...");
        loadPlayerClassesFromJson();
        log.info("Player class data initialization completed.");
    }

    private void loadPlayerClassesFromJson() {
        try {
            ClassPathResource resource = new ClassPathResource("sample-data.json");
            List<PlayerClass> playerClasses = objectMapper.readValue(
                    resource.getInputStream(),
                    new TypeReference<>() {
                    }
            );

            for (PlayerClass playerClass : playerClasses) {
                if (playerClass.getParentId() != null && playerClass.getParentId() == 0) {
                    playerClass.setParentId(null);
                }
                playerClassService.save(playerClass);
            }
        } catch (IOException e) {
            log.error("Failed to load player classes from JSON", e);
            throw new DataInitializationException("Failed to initialize player class data", e);
        }
    }
}
