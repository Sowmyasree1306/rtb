package com.example.ClickMapAggregator.repository;

import com.example.ClickMapAggregator.model.CampaignVideo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<CampaignVideo, Long> {
    List<CampaignVideo> findAll();
    Optional<CampaignVideo> findByIdAndCampaignId(Long id, Long campaignId);
}
