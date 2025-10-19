package com.example.playerclasses.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HierarchicalPlayerClassDto {

    @JsonProperty("Name")
    private String name;

    @JsonProperty("Color")
    private String color;

    @JsonProperty("Sub Classes")
    private List<HierarchicalPlayerClassDto> subClasses;
}
