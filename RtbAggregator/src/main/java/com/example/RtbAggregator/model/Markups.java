package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Markups {
    @JsonProperty("0")
    private MarkupItem system;
    @JsonProperty("1")
    private MarkupItem agency;
}