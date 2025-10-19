package com.example.playerclasses;

import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.repository.PlayerClassRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb-integration")
class HierarchicalPlayerClassApplicationTest {

    @Autowired
    private PlayerClassRepository playerClassRepository;

    @Test
    void contextLoads() {
        assertNotNull(playerClassRepository);
    }

    @Test
    void playerClassDataIsPopulatedOnStartup() {
        List<PlayerClass> allPlayerClasses = playerClassRepository.findAll();
        assertEquals(15, allPlayerClasses.size());

        assertTrue(allPlayerClasses.stream().anyMatch(playerClass -> "Warrior".equals(playerClass.getName())));
        assertTrue(allPlayerClasses.stream().anyMatch(playerClass -> "Assassin".equals(playerClass.getName())));
    }
}
