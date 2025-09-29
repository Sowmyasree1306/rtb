package com.example.ClickMapAggregator.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "banner_videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignVideo {
    @Id
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    @Column(name = "vast_video_width")
    private Integer width;
    @Column(name = "vast_video_height")
    private Integer height;
    @Column(name = "click_map", columnDefinition = "JSON")
    private String clickMap;
}