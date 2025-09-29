package com.example.ClickMapAggregator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.ClickMapAggregator.model.*;
import com.example.ClickMapAggregator.repository.AggregatedClickMapElasticRepository;
import com.example.ClickMapAggregator.util.TimestampUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AggregationService {

    @Value("${app.gridSize}")
    private Integer gridSize;
    @Value("${app.aggregation.intervalSecs}")
    private Long intervalSecs;
    @Value("${app.aggregation.intervalStr}")
    private String intervalStr;
    @Value("${app.enableAggSend}")
    private boolean enableAggSend;
    @Value("${app.esAggIndex}")
    private String esAggIndex;

    private final CampaignDataService campaignDataService;
    private final AggregatedClickMapElasticRepository elasticRepository;
    private final ObjectMapper objectMapper;

    private final ConcurrentHashMap<RecordKey, ConcurrentHashMap<Position, CountFields>> aggClicks = new ConcurrentHashMap<>();

    public AggregationService(CampaignDataService campaignDataService,
                              AggregatedClickMapElasticRepository elasticRepository,
                              ObjectMapper objectMapper) {
        this.campaignDataService = campaignDataService;
        this.elasticRepository = elasticRepository;
        this.objectMapper = objectMapper;
    }

    public void addClickCount(ClickEvent clickEvent) {
        // Calculate interval timestamp
        TimestampUtil.IntervalInfo intervalInfo = TimestampUtil.getIntervalInfo(clickEvent.getTimestamp(), intervalSecs);

        RecordKey key = new RecordKey(
                clickEvent.getCampaignId(),
                clickEvent.getCreativeId(),
                intervalStr,
                intervalInfo.getIntervalStr()
        );

        int x = clickEvent.getX() / gridSize;
        int y = clickEvent.getY() / gridSize;
        Position pos = new Position(x, y);

        aggClicks.computeIfAbsent(key, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(pos, p -> new CountFields(null, intervalInfo.getIntervalMs(), intervalInfo.getIntervalTm()))
                .increment();
    }

    @Scheduled(fixedRateString = "${app.aggregation.intervalSecs}000")
    public void writeLastInterval() {
        log.info("Scheduled aggregation run at {}.", LocalDateTime.now());

        campaignDataService.loadCampaignData();

        long currentEpochMs = System.currentTimeMillis();
        TimestampUtil.IntervalInfo currentInterval = TimestampUtil.getIntervalInfo(currentEpochMs, intervalSecs);
        long previousIntervalMs = currentInterval.getIntervalMs() - (intervalSecs * 1000);

        Set<RecordKey> keysToProcess = aggClicks.keySet().stream()
                .filter(key -> {
                    return aggClicks.get(key).values().stream()
                            .anyMatch(countFields -> countFields.getIntervalTs() <= previousIntervalMs);
                })
                .collect(Collectors.toSet());

        processAndWriteAggregatedRecords(keysToProcess);
    }

    @Scheduled(fixedDelay = Long.MAX_VALUE, initialDelay = Long.MAX_VALUE)
    public void onShutdown() {
        log.warn("Application shutdown detected. Processing remaining aggregated records.");
        processAndWriteAggregatedRecords(aggClicks.keySet());
        log.info("Finished sending remaining writes.");
    }


    private void processAndWriteAggregatedRecords(Set<RecordKey> keysToProcess) {
        for (RecordKey k : keysToProcess) {
            log.debug("Processing entry key: {}", k);

            Long campaignId = k.getCampaignId();
            Long creativeId = k.getCreativeId();

            CampaignCreativeDetails campaignRec = campaignDataService.findCampaignCreativeDetails(creativeId);
            if (campaignRec.getWidth() == null || campaignRec.getHeight() == null || campaignRec.getAdType() == null) {
                log.warn("Could not find creative details for CampaignID: {}, CreativeID: {}. Skipping aggregation.", campaignId, creativeId);
                aggClicks.remove(k);
                continue;
            }

            int creativeHeight = campaignRec.getHeight();
            int creativeWidth = campaignRec.getWidth();

            int gridHeight = creativeHeight / gridSize;
            int gridWidth = creativeWidth / gridSize;
            int maxPos = gridWidth * gridHeight;
            if (maxPos <= 0) {
                log.warn("Invalid creative dimensions or gridSize for CampaignID: {}, CreativeID: {}. Height: {}, Width: {}, GridSize: {}. Skipping aggregation.",
                        campaignId, creativeId, creativeHeight, creativeWidth, gridSize);
                aggClicks.remove(k);
                continue;
            }

            List<Integer> values = new ArrayList<>(maxPos);
            for (int i = 0; i < maxPos; i++) {
                values.add(0);
            }

            LocalDateTime intervalTime = null;
            ConcurrentHashMap<Position, CountFields> positions = aggClicks.get(k);

            if (positions == null || positions.isEmpty()) {
                aggClicks.remove(k);
                continue;
            }

            for (Map.Entry<Position, CountFields> entry : positions.entrySet()) {
                Position pos = entry.getKey();
                CountFields countFields = entry.getValue();

                int xyIndex = (pos.getX() * gridWidth) + pos.getY();
                if (xyIndex >= 0 && xyIndex < maxPos) {
                    values.set(xyIndex, values.get(xyIndex) + countFields.getCount().intValue());
                    if (intervalTime == null) {
                        intervalTime = countFields.getIntervalTm();
                    }
                } else {
                    log.debug("Position X: {}, Y: {} (calculated index {}) out of range [0, {}) for creative {}x{} with gridSize {}. Skipping.",
                            pos.getX(), pos.getY(), xyIndex, maxPos, creativeWidth, creativeHeight, gridSize);
                }
            }

            if (intervalTime == null) {
                log.warn("No valid interval timestamp found for RecordKey: {}. Skipping write.", k);
                aggClicks.remove(k);
                continue;
            }

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            AggregatedClickMap aggrec = new AggregatedClickMap(
                    null,
                    campaignId,
                    creativeId,
                    campaignRec.getAdType(),
                    intervalStr,
                    intervalTime,
                    now,
                    gridWidth,
                    gridHeight,
                    gridSize,
                    values
            );

            String docId = String.format("%d_%d_%s_%s_%s",
                    aggrec.getCampaignId(), aggrec.getCreativeId(), aggrec.getInterval(),
                    aggrec.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    aggrec.getDbTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            aggrec.setId(docId);

            try {
                String jsonStr = objectMapper.writeValueAsString(aggrec);
                log.info("Agg record: {}", jsonStr);

                ClickMapData clickMapData = new ClickMapData(gridHeight, gridWidth, gridSize, values);
                String clickMapJson = objectMapper.writeValueAsString(clickMapData);
                campaignDataService.updateCreativeClickMap(creativeId, campaignRec.getAdType(), clickMapJson);

                if (enableAggSend) {
                    elasticRepository.save(aggrec);
                    log.debug("Successfully indexed record to Elasticsearch: {}", docId);
                }
            } catch (JsonProcessingException e) {
                log.error("Error serializing aggregation record to JSON for key {}: {}", k, e.getMessage());
            } catch (Exception e) {
                log.error("Error writing aggregated record for key {}: {}", k, e.getMessage(), e);
            } finally {
                aggClicks.remove(k);
            }
        }
    }
}
