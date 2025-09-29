package com.example.ClickMapAggregator.util;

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