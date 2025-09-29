package com.example.nobidagg.service;

import com.example.nobidagg.dto.CampaignCreativeFields;
import com.example.nobidagg.model.CampaignBannerFields;
import com.example.nobidagg.model.CampaignVideoFields;
import com.example.nobidagg.repository.CampaignBannerRepository;
import com.example.nobidagg.repository.CampaignVideoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    @Autowired
    private CampaignBannerRepository campaignBannerRepository;

    @Autowired
    private CampaignVideoRepository campaignVideoRepository;

    private ConcurrentMap<String, CampaignCreativeFields> campaignBannerCache = new ConcurrentHashMap<>();
    private ConcurrentMap<String, CampaignCreativeFields> campaignVideoCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        readMySQLTables();
    }

    public boolean readMySQLTables() {
        log.info("Reading MySQL tables for campaign data...");
        try {
            List<CampaignBannerFields> bannerRecords = campaignBannerRepository.findAllRunnableCampaignBanners();
            campaignBannerCache.clear();
            bannerRecords.forEach(rec -> {
                String key = rec.getId() + "_" + rec.getBannerId();
                campaignBannerCache.put(key, CampaignCreativeFields.builder()
                        .regions(rec.getRegions())
                        .extLineId(rec.getExtLineId())
                        .mediaPlanId(rec.getMediaPlanId())
                        .clientId(rec.getClientId())
                        .extCreativeId(rec.getExtCreativeId())
                        .build());
            });
            log.info("{} Campaign-Banner records read.", bannerRecords.size());

            List<CampaignVideoFields> videoRecords = campaignVideoRepository.findAllRunnableCampaignVideos();
            campaignVideoCache.clear();
            videoRecords.forEach(rec -> {
                String key = rec.getId() + "_" + rec.getVideoId();
                campaignVideoCache.put(key, CampaignCreativeFields.builder()
                        .regions(rec.getRegions())
                        .extLineId(rec.getExtLineId())
                        .mediaPlanId(rec.getMediaPlanId())
                        .clientId(rec.getClientId())
                        .extCreativeId(rec.getExtCreativeId())
                        .build());
            });
            log.info("{} Campaign-Video records read.", videoRecords.size());
            return false; // No error
        } catch (Exception e) {
            log.error("MySQL error on initial read: {}", e.getMessage(), e);
            return true; // Error occurred
        }
    }

    public CampaignCreativeFields findCampaign(String campaignIDStr, String creativeIDStr) {
        try {
            Long campaignID = Long.parseLong(campaignIDStr);
            Long creativeID = Long.parseLong(creativeIDStr);

            String bannerKey = campaignID + "_" + creativeID;
            if (campaignBannerCache.containsKey(bannerKey)) {
                return campaignBannerCache.get(bannerKey);
            }

            String videoKey = campaignID + "_" + creativeID;
            if (campaignVideoCache.containsKey(videoKey)) {
                return campaignVideoCache.get(videoKey);
            }

            Optional<CampaignBannerFields> bannerOpt = campaignBannerRepository.findByIdAndBannerId(campaignID, creativeID);
            if (bannerOpt.isPresent()) {
                CampaignBannerFields rec = bannerOpt.get();
                return CampaignCreativeFields.builder()
                        .regions(rec.getRegions())
                        .extLineId(rec.getExtLineId())
                        .mediaPlanId(rec.getMediaPlanId())
                        .clientId(rec.getClientId())
                        .extCreativeId(rec.getExtCreativeId())
                        .build();
            }

            Optional<CampaignVideoFields> videoOpt = campaignVideoRepository.findByIdAndVideoId(campaignID, creativeID);
            if (videoOpt.isPresent()) {
                CampaignVideoFields rec = videoOpt.get();
                return CampaignCreativeFields.builder()
                        .regions(rec.getRegions())
                        .extLineId(rec.getExtLineId())
                        .mediaPlanId(rec.getMediaPlanId())
                        .clientId(rec.getClientId())
                        .extCreativeId(rec.getExtCreativeId())
                        .build();
            }

        } catch (NumberFormatException e) {
            log.warn("Invalid campaignID or creativeID format: campaignID={}, creativeID={}. Error: {}", campaignIDStr, creativeIDStr, e.getMessage());

        }
        return CampaignCreativeFields.builder().build();
    }
}