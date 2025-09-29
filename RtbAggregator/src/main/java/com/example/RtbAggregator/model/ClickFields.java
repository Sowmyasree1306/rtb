package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickFields {
    @JsonProperty("bid_id")
    private String id;
    @JsonProperty("ad_id")
    private Long campaignId;
    @JsonProperty("creative_id")
    private Long creativeId;
    private String adType;
    private String exchange;
    private Long timestamp;
    private String domain;
}