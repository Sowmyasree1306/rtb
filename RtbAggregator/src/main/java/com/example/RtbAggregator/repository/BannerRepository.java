package com.example.RtbAggregator.repository;

import com.example.RtbAggregator.model.Banner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Long> {
    Optional<Banner> findByIdAndCampaignId(Long id, Long campaignId);
}