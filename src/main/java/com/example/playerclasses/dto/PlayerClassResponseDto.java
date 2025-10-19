package com.example.playerclasses.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PlayerClassResponse", description = "Player class response DTO")
public class PlayerClassResponseDto {
    @Schema(description = "Identifier", example = "1")
    private Long id;

    @Schema(description = "Name of the class", example = "Fighter")
    private String name;

    @Schema(description = "Associated color", example = "blue")
    private String color;

    @Schema(description = "Parent class id (null for root)", example = "1")
    private Long parentId;
}
