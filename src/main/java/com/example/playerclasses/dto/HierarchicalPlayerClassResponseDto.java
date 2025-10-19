package com.example.playerclasses.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for hierarchical player class structure.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "HierarchicalPlayerClassResponse", description = "Hierarchical response for player classes")
public class HierarchicalPlayerClassResponseDto {

    @JsonProperty("Name")
    @Schema(description = "Name of the player class", example = "Warrior")
    private String name;

    @JsonProperty("Color")
    @Schema(description = "Color associated with the player class", example = "red")
    private String color;

    @JsonProperty("Sub Classes")
    @Schema(description = "List of sub-classes in the hierarchy")
    private List<HierarchicalPlayerClassResponseDto> subClasses;
}
