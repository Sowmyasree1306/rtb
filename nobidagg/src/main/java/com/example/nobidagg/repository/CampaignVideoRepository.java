package com.example.nobidagg.repository;

import com.example.nobidagg.model.CampaignVideoFields;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignVideoRepository extends JpaRepository<CampaignVideoFields, Long> {

    @Query(value = "SELECT c.id, v.id AS video_id, c.regions, c.ext_line_id, c.media_plan_id, c.client_id, v.ext_creative_id " +
            "FROM banner_videos v, campaigns c WHERE v.campaign_id = c.id AND c.status = 'runnable'",
            nativeQuery = true)
    List<CampaignVideoFields> findAllRunnableCampaignVideos();

    Optional<CampaignVideoFields> findByIdAndVideoId(Long id, Long videoId);
}