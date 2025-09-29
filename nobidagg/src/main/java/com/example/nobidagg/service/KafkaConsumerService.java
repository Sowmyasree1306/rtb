package com.example.nobidagg.service;

import com.example.nobidagg.NobidaggApplication;
import com.example.nobidagg.dto.ReasonsFields;
import com.example.nobidagg.util.CountFields;
import com.example.nobidagg.util.RecordKey;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.aggregation.interval-seconds:300}")
    private long intervalSecs;

    private static final String INTERVAL_STR = "5m"; // Hardcoded as in Go file
    private static final Pattern Z_SUFFIX_PATTERN = Pattern.compile("\\.00Z$");


    @KafkaListener(topics = {"reasons"}, groupId = "rtb-nobidagg-consumer-group-TEST")
    public void listen(ConsumerRecord<String, String> record) {
        log.debug("Received message from topic {}: partition={}, offset={}, key={}, value={}",
                record.topic(), record.partition(), record.offset(), record.key(), record.value());

        String[] jsonmsgs = record.value().split("\n");
        for (String jsonmsg : jsonmsgs) {
            if (jsonmsg.trim().isEmpty()) {
                continue;
            }
            try {
                ReasonsFields fields = objectMapper.readValue(jsonmsg, ReasonsFields.class);
                addCount(fields);
            } catch (Exception e) {
                log.error("JSON unmarshaling failed for message: {}. Error: {}", jsonmsg, e.getMessage(), e);
            }
        }
    }

    private void addCount(ReasonsFields field) {
        String[] intervalTimestamp = intervalTimestamp(field.getTimestamp(), intervalSecs);
        String ts = intervalTimestamp[0];
        long tsMs = Long.parseLong(intervalTimestamp[1]);
        LocalDateTime tm = LocalDateTime.parse(intervalTimestamp[2], DateTimeFormatter.ISO_DATE_TIME);


        RecordKey key = new RecordKey(
                field.getCampaign(),
                field.getCreative(),
                field.getReason(),
                INTERVAL_STR,
                ts
        );
        CountFields countFields = NobidaggApplication.aggReasons.computeIfAbsent(key, k -> {
            CountFields newFields = new CountFields();
            newFields.setIntervalTs(tsMs);
            newFields.setIntervalTm(tm);
            return newFields;
        });

        countFields.getLock().lock();
        try {
            countFields.getCount().addAndGet(field.getReasoncount());
        } finally {
            countFields.getLock().unlock();
        }
    }

    private String[] intervalTimestamp(long timestampMs, long intervalSeconds) {
        long timestampSec = timestampMs / 1000;

        timestampSec = (timestampSec / intervalSeconds) * intervalSeconds;

        LocalDateTime tm = LocalDateTime.ofInstant(Instant.ofEpochSecond(timestampSec), ZoneOffset.UTC);
        String str = tm.format(DateTimeFormatter.ISO_DATE_TIME);

        Matcher matcher = Z_SUFFIX_PATTERN.matcher(str);
        str = matcher.replaceAll(".000Z");

        long epochMs = tm.toInstant(ZoneOffset.UTC).toEpochMilli();

        log.debug("Interval Time stamp string: {}, {}", str, epochMs);
        return new String[]{str, String.valueOf(epochMs), tm.toString()};
    }
}