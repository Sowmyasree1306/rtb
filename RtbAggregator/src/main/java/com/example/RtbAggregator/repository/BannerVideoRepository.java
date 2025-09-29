package com.example.RtbAggregator.repository;

import com.example.RtbAggregator.model.BannerVideo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BannerVideoRepository extends JpaRepository<BannerVideo, Long> {
    Optional<BannerVideo> findByIdAndCampaignId(Long id, Long campaignId);
}