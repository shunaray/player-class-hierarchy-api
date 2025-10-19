package com.example.playerclasses.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating/updating player classes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PlayerClassRequest", description = "Request model to create a player class")
public class PlayerClassRequestDto {

    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    @Schema(description = "Name of the player class", example = "Fighter")
    private String name;

    @NotBlank(message = "Color must not be blank")
    @Size(min = 2, max = 50, message = "Color must be between 2 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "Color must contain only letters")
    @Schema(description = "Color associated with the player class", example = "blue")
    private String color;

    @Schema(description = "Parent class ID (0 or null for root-level classes)", example = "1")
    private Long parentId;
}
