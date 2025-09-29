package com.example.ClickMapAggregator.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "banners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignBanner {
    @Id
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    private Integer width;
    private Integer height;
    @Column(name = "click_map", columnDefinition = "JSON")
    private String clickMap;
}