package com.example.ClickMapAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignCreativeDetails {
    private Integer height;
    private Integer width;
    private String adType; // "banner" or "video"
}
