package com.example.ClickMapAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickMapData {
    private Integer height;
    private Integer width;
    private Integer gridSize;
    private List<Integer> values;
}
