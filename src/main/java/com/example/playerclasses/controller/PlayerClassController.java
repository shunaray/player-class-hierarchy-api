package com.example.playerclasses.controller;

import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.dto.HierarchicalPlayerClassResponseDto;
import com.example.playerclasses.dto.PlayerClassRequestDto;
import com.example.playerclasses.dto.PlayerClassResponseDto;
import com.example.playerclasses.entity.PlayerClass;
import com.example.playerclasses.exception.ApiError;
import com.example.playerclasses.mapper.PlayerClassMapper;
import com.example.playerclasses.service.PlayerClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

/**
 * REST controller for managing player class hierarchy.
 * <p>
 * API Version: v1
 */
@RestController
@RequestMapping("/api/v1/player-classes")
@RequiredArgsConstructor
@Tag(name = "Player Classes", description = "Operations on player class hierarchy")
public class PlayerClassController {

    private final PlayerClassService playerClassService;
    private final PlayerClassMapper playerClassMapper;

    @PostMapping
    @Operation(summary = "Create a single player class",
            description = "Creates a new player class with validation for parent-child relationships")
    @ApiResponse(responseCode = "201", description = "Player class created successfully",
            content = @Content(schema = @Schema(implementation = PlayerClassResponseDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid input or validation failed",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Circular reference detected",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<PlayerClassResponseDto> createPlayerClass(@Valid @RequestBody PlayerClassRequestDto playerClassRequestDto) {
        PlayerClass entityToSave = playerClassMapper.toEntity(playerClassRequestDto);
        PlayerClass savedEntity = playerClassService.save(entityToSave);
        PlayerClassResponseDto responseDto = playerClassMapper.toDto(savedEntity);
        return ResponseEntity
                .created(UriComponentsBuilder.fromPath("/api/v1/player-classes/{id}")
                        .buildAndExpand(savedEntity.getId()).toUri())
                .body(responseDto);
    }

    @PostMapping("/bulk")
    @Operation(summary = "Create multiple player classes in bulk",
            description = "Creates multiple player classes in a single transaction")
    @ApiResponse(responseCode = "201", description = "All player classes created successfully")
    @ApiResponse(responseCode = "400", description = "Validation failed for one or more entries",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<List<PlayerClassResponseDto>> createPlayerClassesBulk(@Valid @RequestBody List<PlayerClassRequestDto> playerClassRequests) {
        List<PlayerClass> savedEntities = playerClassService.saveAll(playerClassRequests.stream()
                .map(playerClassMapper::toEntity)
                .toList());
        List<PlayerClassResponseDto> responseDtos = savedEntities.stream()
                .map(playerClassMapper::toDto)
                .toList();
        return ResponseEntity.status(201).body(responseDtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a player class by ID",
            description = "Retrieves a single player class by its unique identifier")
    @ApiResponse(responseCode = "200", description = "Player class found",
            content = @Content(schema = @Schema(implementation = PlayerClassResponseDto.class)))
    @ApiResponse(responseCode = "404", description = "Player class not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<PlayerClassResponseDto> getById(@PathVariable Long id) {
        return playerClassService.findById(id)
                .map(playerClassMapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Get all player classes",
            description = "Retrieves a flat list of all player classes without hierarchy")
    @ApiResponse(responseCode = "200", description = "List of all player classes")
    public ResponseEntity<List<PlayerClassResponseDto>> getAll() {
        List<PlayerClassResponseDto> list = playerClassService.findAll().stream()
                .map(playerClassMapper::toDto)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/hierarchy")
    @Operation(summary = "Get hierarchical structure of player classes",
            description = "Retrieves all player classes in a nested hierarchy structure with O(n) complexity")
    @ApiResponse(responseCode = "200", description = "Hierarchical structure built successfully")
    public ResponseEntity<List<HierarchicalPlayerClassResponseDto>> getHierarchicalStructure() {
        List<HierarchicalPlayerClassDto> serviceDtos = playerClassService.getHierarchicalStructure();
        List<HierarchicalPlayerClassResponseDto> resp = serviceDtos.stream()
                .map(playerClassMapper::toHierarchicalResponse)
                .toList();
        return ResponseEntity.ok(resp);
    }
}
