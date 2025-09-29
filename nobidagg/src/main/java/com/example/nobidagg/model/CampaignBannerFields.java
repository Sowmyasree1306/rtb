package com.example.nobidagg.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "campaigns_banners_view")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignBannerFields {
    @Id
    private Long id;

    @Column(name = "banner_id")
    private Long bannerId;

    private String regions;

    @Column(name = "ext_line_id")
    private Long extLineId;

    @Column(name = "media_plan_id")
    private Long mediaPlanId;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "ext_creative_id")
    private Long extCreativeId;
}