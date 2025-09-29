package com.example.RtbAggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "banners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Banner {
    @Id
    private Long id;
    @Column(name = "campaign_id")
    private Long campaignId;
    private Integer width;
    private Integer height;
    @Column(name = "ext_creative_id")
    private Long extCreativeId;
    @Column(name = "width_height_list")
    private String widthHeightList;
    @Column(name = "width_range")
    private String widthRange;
    @Column(name = "height_range")
    private String heightRange;
}