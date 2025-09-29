package com.example.nobidagg.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CampaignCreativeFields {
    private String regions;
    private Long extLineId;
    private Long mediaPlanId;
    private Long clientId;
    private Long extCreativeId;
}