package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarkupItem {
    @JsonProperty("type")
    private Long type;
    @JsonProperty("value")
    private Long value;
}