package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BidFields {
    @JsonProperty("oidStr")
    private String id;
    @JsonProperty("adid")
    private Long campaignId;
    @JsonProperty("crid")
    private Long creativeId;
    private String adType;
    private String domain;
    private String exchange;
    private Double cost;
    private Long timestamp;
}
