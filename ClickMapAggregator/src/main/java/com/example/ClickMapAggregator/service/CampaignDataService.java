package com.example.ClickMapAggregator.service;

import com.example.ClickMapAggregator.model.CampaignBanner;
import com.example.ClickMapAggregator.model.CampaignVideo;
import com.example.ClickMapAggregator.repository.BannerRepository;
import com.example.ClickMapAggregator.repository.VideoRepository;
import com.example.ClickMapAggregator.model.CampaignCreativeDetails;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CampaignDataService {

    private final BannerRepository bannerRepository;
    private final VideoRepository videoRepository;

    private final Map<Long, CampaignCreativeDetails> creativeDetailsCache = new ConcurrentHashMap<>();

    public CampaignDataService(BannerRepository bannerRepository, VideoRepository videoRepository) {
        this.bannerRepository = bannerRepository;
        this.videoRepository = videoRepository;
    }

    @PostConstruct
    public void init() {
        log.info("Initializing campaign and creative data cache from MySQL...");
        loadCampaignData();
    }

    public void loadCampaignData() {
        creativeDetailsCache.clear();

        List<CampaignBanner> banners = bannerRepository.findAll();
        for (CampaignBanner banner : banners) {
            creativeDetailsCache.put(banner.getId(), new CampaignCreativeDetails(
                    banner.getHeight(), banner.getWidth(), "banner"
            ));
        }
        log.info("{} Campaign-Banner records loaded.", banners.size());

        List<CampaignVideo> videos = videoRepository.findAll();
        for (CampaignVideo video : videos) {
            creativeDetailsCache.put(video.getId(), new CampaignCreativeDetails(
                    video.getHeight(), video.getWidth(), "video"
            ));
        }
        log.info("{} Campaign-Video records loaded.", videos.size());
    }

    public CampaignCreativeDetails findCampaignCreativeDetails(Long creativeId) {
        return creativeDetailsCache.getOrDefault(creativeId, new CampaignCreativeDetails());
    }

    public void updateCreativeClickMap(Long creativeId, String adType, String clickMapJson) {
        if ("banner".equalsIgnoreCase(adType)) {
            bannerRepository.findById(creativeId).ifPresent(banner -> {
                banner.setClickMap(clickMapJson);
                bannerRepository.save(banner);
            });
        } else if ("video".equalsIgnoreCase(adType)) {
            videoRepository.findById(creativeId).ifPresent(video -> {
                video.setClickMap(clickMapJson);
                videoRepository.save(video);
            });
        } else {
            log.warn("Unknown adType '{}' for creative ID {}. Cannot update click map.", adType, creativeId);
        }
    }
}