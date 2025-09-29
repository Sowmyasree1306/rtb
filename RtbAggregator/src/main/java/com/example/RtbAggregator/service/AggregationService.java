package com.example.RtbAggregator.service;

import com.example.RtbAggregator.event.RtbMessageEvent;
import com.example.RtbAggregator.model.*;
import com.example.RtbAggregator.repository.AggCounterElasticRepository;
import com.example.RtbAggregator.repository.DomainCounterElasticRepository;
import com.example.RtbAggregator.util.TimestampUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class AggregationService {

    @Value("${app.aggregation.intervalSecs}")
    private Long intervalSecs;
    @Value("${app.aggregation.intervalStr}")
    private String intervalStr;
    @Value("${app.enableDomainAgg}")
    private boolean enableDomainAgg;
    @Value("${app.disableAggSend}")
    private boolean disableAggSend;
    @Value("${app.enableAggArraySend}")
    private boolean enableAggArraySend;
    @Value("${app.esAggIndex}")
    private String esAggIndex;
    @Value("${app.esAggDomainIndex}")
    private String esAggDomainIndex;

    private final DbDataLoaderService dbDataLoaderService;
    private final AggCounterElasticRepository aggCounterElasticRepository;
    private final DomainCounterElasticRepository domainCounterElasticRepository;
    private final KafkaConsumerService kafkaConsumerService;

    private final ConcurrentHashMap<AggregationKey, CountFields> aggBids = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, CountFields> aggWins = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, SumFields> aggCosts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, SumFields> aggAdvPrice = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, SumFields> aggAgencyPrice = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, CountFields> aggPixels = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, CountFields> aggClicks = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<AggregationKey, CountFields> aggWinsDom = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, SumFields> aggCostsDom = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, CountFields> aggPixelsDom = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<AggregationKey, CountFields> aggClicksDom = new ConcurrentHashMap<>();

    public AggregationService(DbDataLoaderService dbDataLoaderService,
                              AggCounterElasticRepository aggCounterElasticRepository,
                              DomainCounterElasticRepository domainCounterElasticRepository, KafkaConsumerService kafkaConsumerService) {
        this.dbDataLoaderService = dbDataLoaderService;
        this.aggCounterElasticRepository = aggCounterElasticRepository;
        this.domainCounterElasticRepository = domainCounterElasticRepository;
        this.kafkaConsumerService = kafkaConsumerService;
    }

    @EventListener
    public <T> void handleRtbMessageEvent(RtbMessageEvent<T> event) {
        String topic = event.getTopic();
        T payload = event.getPayload();

        switch (topic) {
            case "bids":
                addBid((BidFields) payload);
                break;
            case "wins":
                addWin((WinFields) payload);
                break;
            case "pixels":
                addPixel((PixelFields) payload);
                break;
            case "clicks":
                addClick((ClickFields) payload);
                break;
            default:
                log.warn("Unexpected topic {} in RtbMessageEvent", topic);
        }
    }


    public void addBid(BidFields field) {
        TimestampUtil.IntervalInfo intervalInfo = TimestampUtil.getIntervalInfo(field.getTimestamp(), intervalSecs);
        AggregationKey key = AggregationKey.forRtb(field.getCampaignId(), field.getCreativeId(), field.getExchange(),
                intervalStr, intervalInfo.getIntervalStr(), field.getAdType());

        aggBids.computeIfAbsent(key, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
        aggBids.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());
    }

    public void addWin(WinFields field) {
        TimestampUtil.IntervalInfo intervalInfo = TimestampUtil.getIntervalInfo(field.getTimestamp(), intervalSecs);
        AggregationKey key = AggregationKey.forRtb(field.getCampaignId(), field.getCreativeId(), field.getExchange(),
                intervalStr, intervalInfo.getIntervalStr(), field.getAdType());

        aggWins.computeIfAbsent(key, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
        aggWins.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        aggCosts.computeIfAbsent(key, k -> new SumFields()).add(field.getPrice());
        aggCosts.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        double advPrice = field.getPrice() / (1.0 - (double) field.getMarkups().getSystem().getValue() / 100.0);
        aggAdvPrice.computeIfAbsent(key, k -> new SumFields()).add(advPrice);
        aggAdvPrice.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        double agencyPrice = field.getPrice() / ((1.0 - (double) field.getMarkups().getSystem().getValue() / 100.0) *
                (1.0 - (double) field.getMarkups().getAgency().getValue() / 100.0));
        aggAgencyPrice.computeIfAbsent(key, k -> new SumFields()).add(agencyPrice);
        aggAgencyPrice.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        if (enableDomainAgg) {
            AggregationKey domainKey = AggregationKey.forDomain(field.getCampaignId(), intervalStr, intervalInfo.getIntervalStr(), field.getDomain());
            aggWinsDom.computeIfAbsent(domainKey, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
            aggWinsDom.get(domainKey).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

            aggCostsDom.computeIfAbsent(domainKey, k -> new SumFields()).add(field.getPrice());
            aggCostsDom.get(domainKey).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());
        }
    }

    public void addPixel(PixelFields field) {
        TimestampUtil.IntervalInfo intervalInfo = TimestampUtil.getIntervalInfo(field.getTimestamp(), intervalSecs);
        AggregationKey key = AggregationKey.forRtb(field.getCampaignId(), field.getCreativeId(), field.getExchange(),
                intervalStr, intervalInfo.getIntervalStr(), "unknown");

        aggPixels.computeIfAbsent(key, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
        aggPixels.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        if (enableDomainAgg) {
            AggregationKey domainKey = AggregationKey.forDomain(field.getCampaignId(), intervalStr, intervalInfo.getIntervalStr(), field.getDomain());
            aggPixelsDom.computeIfAbsent(domainKey, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
            aggPixelsDom.get(domainKey).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());
        }
    }

    public void addClick(ClickFields field) {
        TimestampUtil.IntervalInfo intervalInfo = TimestampUtil.getIntervalInfo(field.getTimestamp(), intervalSecs);
        AggregationKey key = AggregationKey.forRtb(field.getCampaignId(), field.getCreativeId(), field.getExchange(),
                intervalStr, intervalInfo.getIntervalStr(), "unknown");

        aggClicks.computeIfAbsent(key, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
        aggClicks.get(key).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());

        if (enableDomainAgg) {
            AggregationKey domainKey = AggregationKey.forDomain(field.getCampaignId(), intervalStr, intervalInfo.getIntervalStr(), field.getDomain());
            aggClicksDom.computeIfAbsent(domainKey, k -> new CountFields()).increment(field.getId(), enableAggArraySend);
            aggClicksDom.get(domainKey).setIntervalInfo(intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm());
        }
    }



@Scheduled(fixedRateString = "${app.aggregation.intervalSecs}000")
    public void writeLastInterval() {
        log.info("Scheduled aggregation run at {}.", LocalDateTime.now());

        dbDataLoaderService.loadAllData();

        long currentEpochMs = System.currentTimeMillis();
        TimestampUtil.IntervalInfo currentInterval = TimestampUtil.getIntervalInfo(currentEpochMs, intervalSecs);
        long previousIntervalMs = currentInterval.getIntervalMs() - (intervalSecs * 1000);

        Set<AggregationKey> rtbKeysToProcess = getKeysForProcessing(previousIntervalMs, aggBids, aggWins, aggPixels, aggClicks);
        Set<AggregationKey> domainKeysToProcess = getKeysForProcessing(previousIntervalMs, aggWinsDom, aggPixelsDom, aggClicksDom);

        writeRtbAggregations(rtbKeysToProcess);
        if (enableDomainAgg) {
            writeDomainAggregations(domainKeysToProcess);
        }

        logSubCounters();
    }

    @PreDestroy
    public void onShutdown() {
        log.warn("Application shutdown detected. Processing remaining aggregated records.");
        Set<AggregationKey> rtbKeysToProcess = getKeysForProcessing(Long.MAX_VALUE, aggBids, aggWins, aggPixels, aggClicks);
        Set<AggregationKey> domainKeysToProcess = getKeysForProcessing(Long.MAX_VALUE, aggWinsDom, aggPixelsDom, aggClicksDom);

        writeRtbAggregations(rtbKeysToProcess);
        if (enableDomainAgg) {
            writeDomainAggregations(domainKeysToProcess);
        }
        log.info("Finished sending remaining writes.");
        logSubCounters();
    }

    private Set<AggregationKey> getKeysForProcessing(long thresholdMs, ConcurrentHashMap<AggregationKey, CountFields>... countMaps) {
        Set<AggregationKey> keys = ConcurrentHashMap.newKeySet();
        for (ConcurrentHashMap<AggregationKey, CountFields> map : countMaps) {
            map.forEach((key, fields) -> {
                if (fields.getIntervalTs().get() <= thresholdMs) {
                    keys.add(key);
                }
            });
        }
        return keys;
    }

    private void writeRtbAggregations(Set<AggregationKey> keysToProcess) {
        for (AggregationKey key : keysToProcess) {
            log.info("Writing RTB entry key {}.", key);

            Long campaignId = key.getCampaignId();
            Long creativeId = key.getCreativeId();
            String exchange = key.getExchange();
            String adType = key.getAdType();

            Campaign campaignRec = dbDataLoaderService.findCampaignById(campaignId).orElse(new Campaign());
            Banner bannerRec = null;
            BannerVideo videoRec = null;
            boolean foundCreative = false;
            String finalAdType = adType;
            String widthHeightList = "";
            Long extCreativeId = 0L;

            if (!"video".equalsIgnoreCase(finalAdType)) {
                Optional<Banner> bannerOpt = dbDataLoaderService.findBannerById(campaignId, creativeId);
                if (bannerOpt.isPresent()) {
                    bannerRec = bannerOpt.get();
                    finalAdType = "banner";
                    foundCreative = true;
                    log.debug("Found banner for creative ID {}.", creativeId);
                }
            }

            if (!foundCreative) {
                Optional<BannerVideo> videoOpt = dbDataLoaderService.findBannerVideoById(campaignId, creativeId);
                if (videoOpt.isPresent()) {
                    videoRec = videoOpt.get();
                    finalAdType = "video";
                    foundCreative = true;
                    log.debug("Found video for creative ID {}.", creativeId);
                } else if ("video".equalsIgnoreCase(finalAdType)) {
                    Optional<Banner> bannerOpt = dbDataLoaderService.findBannerById(campaignId, creativeId);
                    if (bannerOpt.isPresent()) {
                        bannerRec = bannerOpt.get();
                        finalAdType = "banner";
                        foundCreative = true;
                        log.debug("Video not found, but found as banner for creative ID {}.", creativeId);
                    } else {
                        finalAdType = "unknown";
                        log.debug("Creative ID {} not found in banners or videos. Set to Unknown.", creativeId);
                    }
                } else {
                    finalAdType = "unknown";
                    log.debug("Creative ID {} not found in banners or videos. Set to Unknown.", creativeId);
                }
            }

            if ("banner".equalsIgnoreCase(finalAdType) && bannerRec != null) {
                extCreativeId = bannerRec.getExtCreativeId();
                widthHeightList = dbDataLoaderService.getWidthHeightList(bannerRec);
            } else if ("video".equalsIgnoreCase(finalAdType) && videoRec != null) {
                extCreativeId = videoRec.getExtCreativeId();
                if (videoRec.getWidth() != null && videoRec.getHeight() != null) {
                    widthHeightList = String.format("%dx%d", videoRec.getWidth(), videoRec.getHeight());
                }
            }

            LocalDateTime intervalTime = null;
            if (aggBids.containsKey(key) && aggBids.get(key).getCount() > 0) {
                intervalTime = aggBids.get(key).getIntervalTm().get();
            } else if (aggWins.containsKey(key) && aggWins.get(key).getCount() > 0) {
                intervalTime = aggWins.get(key).getIntervalTm().get();
            } else if (aggPixels.containsKey(key) && aggPixels.get(key).getCount() > 0) {
                intervalTime = aggPixels.get(key).getIntervalTm().get();
            } else if (aggClicks.containsKey(key) && aggClicks.get(key).getCount() > 0) {
                intervalTime = aggClicks.get(key).getIntervalTm().get();
            } else {
                intervalTime = LocalDateTime.now(ZoneOffset.UTC);
            }

            AdSize adsize = new AdSize(finalAdType, extCreativeId, widthHeightList);
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

            AggCounter aggrec = new AggCounter(
                    null,
                    campaignId,
                    creativeId,
                    adsize,
                    finalAdType,
                    exchange,
                    extCreativeId,
                    campaignRec.getExtLineId(),
                    intervalStr,
                    campaignRec.getMediaPlanId(),
                    campaignRec.getRegions(),
                    campaignRec.getClientId(),
                    intervalTime,
                    now,
                    aggBids.getOrDefault(key, new CountFields()).getCount(),
                    aggWins.getOrDefault(key, new CountFields()).getCount(),
                    aggPixels.getOrDefault(key, new CountFields()).getCount(),
                    aggClicks.getOrDefault(key, new CountFields()).getCount(),
                    aggCosts.getOrDefault(key, new SumFields()).getSum(),
                    enableAggArraySend ? aggBids.getOrDefault(key, new CountFields()).getIds() : null,
                    enableAggArraySend ? aggWins.getOrDefault(key, new CountFields()).getIds() : null,
                    enableAggArraySend ? aggPixels.getOrDefault(key, new CountFields()).getIds() : null,
                    enableAggArraySend ? aggClicks.getOrDefault(key, new CountFields()).getIds() : null,
                    aggAdvPrice.getOrDefault(key, new SumFields()).getSum(),
                    aggAgencyPrice.getOrDefault(key, new SumFields()).getSum()
            );

            String recID = String.format("%d_%d_%s_%s_%s_%d",
                    campaignId, creativeId, exchange, intervalStr, finalAdType, now.toEpochSecond(ZoneOffset.UTC));
            aggrec.setId(recID);

            log.info("Agg record: {}.", aggrec);
            if (!disableAggSend) {
                try {
                    aggCounterElasticRepository.save(aggrec);
                    log.info("Indexed agg record {} to index {}, {}.", aggrec.getId(), esAggIndex, aggrec);
                } catch (Exception e) {
                    log.error("Error indexing RTB aggregation record {}: {}", aggrec.getId(), e.getMessage(), e);
                }
            } else {
                log.info("Skipping ES send. Indexed agg record {} to index {}, {}.", aggrec.getId(), esAggIndex, aggrec);
            }

            aggBids.remove(key);
            aggWins.remove(key);
            aggPixels.remove(key);
            aggClicks.remove(key);
            aggCosts.remove(key);
            aggAdvPrice.remove(key);
            aggAgencyPrice.remove(key);
        }
    }

    private void writeDomainAggregations(Set<AggregationKey> keysToProcess) {
        for (AggregationKey key : keysToProcess) {
            log.info("Writing domain entry key {}.", key);

            Long campaignId = key.getCampaignId();
            String domain = key.getDomain();

            Campaign campaignRec = dbDataLoaderService.findCampaignById(campaignId).orElse(new Campaign());

            LocalDateTime intervalTime = null;
            if (aggWinsDom.containsKey(key) && aggWinsDom.get(key).getCount()> 0) {
                intervalTime = aggWinsDom.get(key).getIntervalTm().get();
            } else if (aggPixelsDom.containsKey(key) && aggPixelsDom.get(key).getCount() > 0) {
                intervalTime = aggPixelsDom.get(key).getIntervalTm().get();
            } else if (aggClicksDom.containsKey(key) && aggClicksDom.get(key).getCount() > 0) {
                intervalTime = aggClicksDom.get(key).getIntervalTm().get();
            } else {
                intervalTime = LocalDateTime.now(ZoneOffset.UTC);
            }

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

            DomainCounter aggrec = new DomainCounter(
                    key.toString(),
                    campaignId,
                    domain,
                    campaignRec.getExtLineId(),
                    intervalStr,
                    campaignRec.getMediaPlanId(),
                    campaignRec.getClientId(),
                    campaignRec.getRegions(),
                    intervalTime,
                    now,
                    aggWinsDom.getOrDefault(key, new CountFields()).getCount(),
                    aggPixelsDom.getOrDefault(key, new CountFields()).getCount(),
                    aggClicksDom.getOrDefault(key, new CountFields()).getCount(),
                    aggCostsDom.getOrDefault(key, new SumFields()).getSum()
            );

            if (!disableAggSend) {
                try {
                    domainCounterElasticRepository.save(aggrec);
                    log.info("Indexed domain agg record {} to index {}, {}.", aggrec.getId(), esAggDomainIndex, aggrec);
                } catch (Exception e) {
                    log.error("Error indexing Domain aggregation record {}: {}", aggrec.getId(), e.getMessage(), e);
                }
            } else {
                log.info("Skipping ES send. Indexed domain agg record {} to index {}, {}.", aggrec.getId(), esAggDomainIndex, aggrec);
            }

            aggWinsDom.remove(key);
            aggPixelsDom.remove(key);
            aggClicksDom.remove(key);
            aggCostsDom.remove(key);
        }
    }

    private void logSubCounters() {
        kafkaConsumerService.getSubCounter().forEach((topic, count) ->
                log.info("Number of subscribe messages for {}: {}", topic, count.get()));
        kafkaConsumerService.clearSubCounter();
    }
}