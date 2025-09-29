package com.example.RtbAggregator.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Slf4j
public class TimestampUtil {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IntervalInfo {
        private String intervalStr;
        private Long intervalMs;
        private LocalDateTime intervalTm;
    }
    public static IntervalInfo getIntervalInfo(Long timestampMs, Long intervalSecs) {
        if (timestampMs == null || intervalSecs == null || intervalSecs <= 0) {
            log.warn("Invalid timestampMs ({}) or intervalSecs ({}). Returning current time.", timestampMs, intervalSecs);
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            return new IntervalInfo(now.format(DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC)), now.toInstant(ZoneOffset.UTC).toEpochMilli(), now);
        }

        long timestampSecs = timestampMs / 1000;

        long roundedTimestampSecs = (timestampSecs / intervalSecs) * intervalSecs;

        Instant instant = Instant.ofEpochSecond(roundedTimestampSecs);
        LocalDateTime tm = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        String str = tm.format(DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC));

        long epochMs = instant.toEpochMilli();

        log.debug("Interval Time stamp string: {}, {}", str, epochMs);
        return new IntervalInfo(str, epochMs, tm);
    }
}