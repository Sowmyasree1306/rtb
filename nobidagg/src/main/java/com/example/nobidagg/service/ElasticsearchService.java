package com.example.nobidagg.service;

import com.example.nobidagg.document.AggCounter;
import com.example.nobidagg.dto.CampaignCreativeFields;
import com.example.nobidagg.repository.AggCounterRepository;
import com.example.nobidagg.util.CountFields;
import com.example.nobidagg.util.RecordKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
public class ElasticsearchService {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchService.class);

    @Autowired
    private AggCounterRepository aggCounterRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private CampaignService campaignService;
    @Value("${app.elasticsearch.disable-send:false}")
    private boolean disableElasticSearchSend;

    @Value("${app.elasticsearch.aggregation-index:reasonsagg}")
    private String elasticSearchAggregationIndex;

    public void writeElastic(Set<RecordKey> allkeys, Map<RecordKey, CountFields> aggReasons) {
        if (disableElasticSearchSend) {
            log.info("Elasticsearch sending is disabled. Skipping write operation.");
            return;
        }

        for (RecordKey k : allkeys) {
            log.debug("Processing entry key: {}", k);

            CountFields countFields = aggReasons.get(k);
            if (countFields == null) {
                log.warn("CountFields not found for key: {}", k);
                continue;
            }


            if (countFields.getCount().get() > 0) {
                CampaignCreativeFields campaignRec = campaignService.findCampaign(k.getCampaignID(), k.getCreativeID());

                AggCounter aggrec = new AggCounter();
                aggrec.setCampaignId(Long.parseLong(k.getCampaignID()));
                aggrec.setCreativeId(k.getCreativeID());
                aggrec.setExtCreativeId(campaignRec.getExtCreativeId() != null ? campaignRec.getExtCreativeId() : 0L);
                aggrec.setExtLineId(campaignRec.getExtLineId() != null ? campaignRec.getExtLineId() : 0L);
                aggrec.setInterval(k.getIntervalStr());
                aggrec.setMediaPlanId(campaignRec.getMediaPlanId() != null ? campaignRec.getMediaPlanId() : 0L);
                aggrec.setRegion(campaignRec.getRegions());
                aggrec.setClientId(campaignRec.getClientId() != null ? campaignRec.getClientId() : 0L);
                aggrec.setTimestamp(countFields.getIntervalTm());
                aggrec.setDbTimestamp(LocalDateTime.now());
                aggrec.setReason(k.getReason());
                aggrec.setCount(countFields.getCount().get());

                aggrec.generateId(k.getCampaignID(), k.getCreativeID(), k.getReason(), k.getIntervalStr(), k.getIntervalTs());

                String indexName = AggCounter.getDailyIndexName(elasticSearchAggregationIndex);

                try {
                    elasticsearchOperations.save(aggrec, IndexCoordinates.of(indexName));
                    log.info("Indexed agg record {} to index {}, {}", aggrec.getId(), indexName, aggrec);
                } catch (Exception e) {
                    log.error("Failed to index record {}: {}", aggrec.getId(), e.getMessage(), e);
                }
            }
            aggReasons.remove(k);
        }
    }
}