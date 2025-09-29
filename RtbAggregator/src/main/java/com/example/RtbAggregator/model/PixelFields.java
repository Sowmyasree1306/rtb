package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PixelFields {
    @JsonProperty("pixel_id")
    private String id;

    @JsonProperty("ad_id")
    private Long campaignId;

    @JsonProperty("creative_id")
    private Long creativeId;

    @JsonProperty("exchange")
    private String exchange;

    @JsonProperty("timestamp")
    private Long timestamp;

    @JsonProperty("domain")
    private String domain;

    private String adType;
}
