package com.example.playerclasses.mapper;

import com.example.playerclasses.dto.HierarchicalPlayerClassDto;
import com.example.playerclasses.dto.HierarchicalPlayerClassResponseDto;
import com.example.playerclasses.dto.PlayerClassRequestDto;
import com.example.playerclasses.dto.PlayerClassResponseDto;
import com.example.playerclasses.entity.PlayerClass;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PlayerClassMapper {

    /**
     * Converts a request DTO to a PlayerClass entity.
     * Normalizes parent ID (converts 0 to null).
     */
    public PlayerClass toEntity(PlayerClassRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }
        Long normalizedParentId = requestDto.getParentId();
        if (normalizedParentId != null && normalizedParentId == 0L) {
            normalizedParentId = null;
        }
        return new PlayerClass(null, requestDto.getName(), requestDto.getColor(), normalizedParentId);
    }

    /**
     * Converts a PlayerClass entity to a response DTO.
     */
    public PlayerClassResponseDto toDto(PlayerClass entity) {
        if (entity == null) {
            return null;
        }
        return new PlayerClassResponseDto(
                entity.getId(),
                entity.getName(),
                entity.getColor(),
                entity.getParentId()
        );
    }

    /**
     * Converts a hierarchical DTO to a hierarchical response DTO.
     * Recursively maps sub-classes.
     */
    public HierarchicalPlayerClassResponseDto toHierarchicalResponse(HierarchicalPlayerClassDto hierarchicalDto) {
        if (hierarchicalDto == null) {
            return null;
        }
        HierarchicalPlayerClassResponseDto responseDto = new HierarchicalPlayerClassResponseDto();
        responseDto.setName(hierarchicalDto.getName());
        responseDto.setColor(hierarchicalDto.getColor());

        List<HierarchicalPlayerClassResponseDto> subClassResponses = Optional.ofNullable(hierarchicalDto.getSubClasses())
                .map(subClasses -> subClasses.stream()
                        .map(this::toHierarchicalResponse)
                        .toList())
                .orElse(null);
        responseDto.setSubClasses(subClassResponses);
        return responseDto;
    }
}
