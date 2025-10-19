package com.example.playerclasses.controller;

import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.service.PlayerClassService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(com.example.playerclasses.controller.PlayerClassController.class)
@Import(com.example.playerclasses.mapper.PlayerClassMapper.class)
class PlayerClassControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlayerClassService playerClassService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_ShouldReturnCreatedEntity() throws Exception {
        // use request dto as controller accepts it now
        com.example.playerclasses.dto.PlayerClassRequestDto inputDto = new com.example.playerclasses.dto.PlayerClassRequestDto("Test", "blue", 1L);
        PlayerClass savedPlayerClass = new PlayerClass(1L, "Test", "blue", 1L);

        when(playerClassService.save(any(PlayerClass.class))).thenReturn(savedPlayerClass);

        mockMvc.perform(post("/api/v1/player-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void getById_ShouldReturnEntity() throws Exception {
        PlayerClass warriorPlayerClass = new PlayerClass(1L, "Warrior", "red", 0L);
        when(playerClassService.findById(1L)).thenReturn(Optional.of(warriorPlayerClass));

        mockMvc.perform(get("/api/v1/player-classes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Warrior"));
    }

    @Test
    void getById_ShouldReturn404WhenNotFound() throws Exception {
        when(playerClassService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/player-classes/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHierarchicalStructure_ShouldReturnHierarchy() throws Exception {
        HierarchicalPlayerClassDto hierarchicalDto = new HierarchicalPlayerClassDto("Warrior", "red", Arrays.asList(
                new HierarchicalPlayerClassDto("Fighter", "blue", null)
        ));

        when(playerClassService.getHierarchicalStructure()).thenReturn(Arrays.asList(hierarchicalDto));

        mockMvc.perform(get("/api/v1/player-classes/hierarchy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].Name").value("Warrior"))
                .andExpect(jsonPath("$[0].Color").value("red"))
                .andExpect(jsonPath("$[0]['Sub Classes'][0].Name").value("Fighter"))
                .andExpect(jsonPath("$[0]['Sub Classes'][0].Color").value("blue"));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenValidationFails() throws Exception {
        com.example.playerclasses.dto.PlayerClassRequestDto invalidDto = new com.example.playerclasses.dto.PlayerClassRequestDto("", "blue", 1L); // Empty name

        mockMvc.perform(post("/api/v1/player-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }
}
