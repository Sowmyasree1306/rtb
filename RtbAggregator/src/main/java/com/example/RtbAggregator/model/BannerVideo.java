package com.example.RtbAggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "banner_videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerVideo {
    @Id
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    @Column(name = "vast_video_width")
    private Integer width;
    @Column(name = "vast_video_height")
    private Integer height;
    @Column(name = "ext_creative_id")
    private Long extCreativeId;
}