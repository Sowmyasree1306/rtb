package com.example.ClickMapAggregator.repository;

import com.example.ClickMapAggregator.model.CampaignBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BannerRepository extends JpaRepository<CampaignBanner, Long> {
    List<CampaignBanner> findAll();
    Optional<CampaignBanner> findByIdAndCampaignId(Long id, Long campaignId);
}
