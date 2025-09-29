package com.example.RtbAggregator.service;

import com.example.RtbAggregator.model.Banner;
import com.example.RtbAggregator.model.BannerVideo;
import com.example.RtbAggregator.model.Campaign;
import com.example.RtbAggregator.repository.BannerRepository;
import com.example.RtbAggregator.repository.BannerVideoRepository;
import com.example.RtbAggregator.repository.CampaignRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class DbDataLoaderService {

    private final CampaignRepository campaignRepository;
    private final BannerRepository bannerRepository;
    private final BannerVideoRepository bannerVideoRepository;

    private final Map<Long, Campaign> campaignCache = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, Banner>> bannerCache = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, BannerVideo>> bannerVideoCache = new ConcurrentHashMap<>();

    private static final Pattern DIMENSION_PATTERN = Pattern.compile("[0-9]+");

    public DbDataLoaderService(CampaignRepository campaignRepository,
                               BannerRepository bannerRepository,
                               BannerVideoRepository bannerVideoRepository) {
        this.campaignRepository = campaignRepository;
        this.bannerRepository = bannerRepository;
        this.bannerVideoRepository = bannerVideoRepository;
    }

    @PostConstruct
    public void init() {
        log.info("Loading initial MySQL data into cache...");
        loadAllData();
    }

    public void loadAllData() {
        campaignCache.clear();
        bannerCache.clear();
        bannerVideoCache.clear();

        List<Campaign> campaigns = campaignRepository.findAll();
        campaigns.forEach(c -> campaignCache.put(c.getId(), c));
        log.info("{} Campaign records loaded.", campaigns.size());

        List<Banner> banners = bannerRepository.findAll();
        banners.forEach(b -> bannerCache.computeIfAbsent(b.getCampaignId(), k -> new ConcurrentHashMap<>()).put(b.getId(), b));
        log.info("{} Banner records loaded.", banners.size());

        List<BannerVideo> videos = bannerVideoRepository.findAll();
        videos.forEach(v -> bannerVideoCache.computeIfAbsent(v.getCampaignId(), k -> new ConcurrentHashMap<>()).put(v.getId(), v));
        log.info("{} Banner Video records loaded.", videos.size());
    }

    public Optional<Campaign> findCampaignById(Long campaignId) {
        return Optional.ofNullable(campaignCache.get(campaignId));
    }

    public Optional<Banner> findBannerById(Long campaignId, Long creativeId) {
        return Optional.ofNullable(bannerCache.getOrDefault(campaignId, new ConcurrentHashMap<>()).get(creativeId));
    }

    public Optional<BannerVideo> findBannerVideoById(Long campaignId, Long creativeId) {
        return Optional.ofNullable(bannerVideoCache.getOrDefault(campaignId, new ConcurrentHashMap<>()).get(creativeId));
    }

    public String getWidthHeightList(Banner banner) {
        if (banner.getWidth() != null && banner.getWidth() > 0 && banner.getHeight() != null && banner.getHeight() > 0) {
            return String.format("%dx%d", banner.getWidth(), banner.getHeight());
        } else if (banner.getWidthHeightList() != null && !banner.getWidthHeightList().isEmpty()) {
            String[] items = banner.getWidthHeightList().split(",");
            return items[0];
        } else if (banner.getWidthRange() != null && !banner.getWidthRange().isEmpty() &&
                banner.getHeightRange() != null && !banner.getHeightRange().isEmpty()) {
            Matcher wMatcher = DIMENSION_PATTERN.matcher(banner.getWidthRange());
            String w = wMatcher.find() ? wMatcher.group() : "";
            Matcher hMatcher = DIMENSION_PATTERN.matcher(banner.getHeightRange());
            String h = hMatcher.find() ? hMatcher.group() : "";
            return w + "x" + h;
        }
        return "";
    }
}
