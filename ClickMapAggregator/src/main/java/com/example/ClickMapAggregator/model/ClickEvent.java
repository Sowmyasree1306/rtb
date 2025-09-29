package com.example.ClickMapAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickEvent {
    @JsonProperty("ad_id")
    private Long campaignId;
    @JsonProperty("creative_id")
    private Long creativeId;
    private String adType;
    private String exchange;
    private Long timestamp;
    private String domain;
    private Integer x;
    private Integer y;
}