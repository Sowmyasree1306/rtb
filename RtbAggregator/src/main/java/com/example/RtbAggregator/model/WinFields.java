package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WinFields {
    @JsonProperty("hash")
    private String id;
    @JsonProperty("adId")
    private Long campaignId;
    @JsonProperty("cridId")
    private Long creativeId;
    private String adType;
    @JsonProperty("pubId")
    private String exchange;
    private Double cost;
    private Double price;
    private Long timestamp;
    private String domain;
    private Markups markups;
    @JsonProperty("adv_price")
    private Double advPrice;
    @JsonProperty("agency_price")
    private Double agencyPrice;
}