package com.example.nobidagg.repository;

import com.example.nobidagg.model.CampaignBannerFields;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignBannerRepository extends JpaRepository<CampaignBannerFields, Long> {

    @Query(value = "SELECT c.id, b.id AS banner_id, c.regions, c.ext_line_id, c.media_plan_id, c.client_id, b.ext_creative_id " +
            "FROM banners b, campaigns c WHERE b.campaign_id = c.id AND c.status = 'runnable'",
            nativeQuery = true)
    List<CampaignBannerFields> findAllRunnableCampaignBanners();

    Optional<CampaignBannerFields> findByIdAndBannerId(Long id, Long bannerId);
}