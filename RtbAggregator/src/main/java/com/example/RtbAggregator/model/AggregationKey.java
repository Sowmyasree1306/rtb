package com.example.RtbAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class AggregationKey {
    private Long campaignId;
    private Long creativeId;
    private String exchange;
    private String interval;
    private String intervalTimestamp;
    private String adType;
    private String domain;

    public static AggregationKey forRtb(Long campaignId, Long creativeId, String exchange, String interval, String intervalTimestamp, String adType) {
        return new AggregationKey(campaignId, creativeId, exchange, interval, intervalTimestamp, adType, null);
    }

    public static AggregationKey forDomain(Long campaignId, String interval, String intervalTimestamp, String domain) {
        String decodedDomain = null;
        try {
            decodedDomain = URLDecoder.decode(domain, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            decodedDomain = domain;
        }
        return new AggregationKey(campaignId, null, null, interval, intervalTimestamp, null, decodedDomain);
    }

    @Override
    public String toString() {
        if (domain != null) {
            return String.format("%d_%s_%s_%s", campaignId, interval, intervalTimestamp, domain);
        } else {
            return String.format("%d_%d_%s_%s_%s_%s", campaignId, creativeId, exchange, interval, intervalTimestamp, adType);
        }
    }
}