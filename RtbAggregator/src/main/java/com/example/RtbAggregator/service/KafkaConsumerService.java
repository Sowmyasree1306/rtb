package com.example.RtbAggregator.service;

import com.example.RtbAggregator.event.RtbMessageEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.RtbAggregator.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class KafkaConsumerService {

    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final ConcurrentHashMap<String, AtomicInteger> subCounter = new ConcurrentHashMap<>();

    public KafkaConsumerService(ObjectMapper objectMapper, ApplicationEventPublisher eventPublisher) {
        this.objectMapper = objectMapper;
        this.eventPublisher = eventPublisher;
    }

    @KafkaListener(topics = {"bids", "wins", "pixels", "clicks"}, groupId = "${spring.kafka.consumer.group-id}")
    public void listen(ConsumerRecord<String, String> record) {
        String topic = record.topic();
        subCounter.computeIfAbsent(topic, k -> new AtomicInteger(0)).incrementAndGet();

        log.debug("Kafka message: {}/{}/{}\t{}\t{}", record.topic(), record.partition(), record.offset(), record.key(), record.value());

        try {
            Object payload;
            switch (topic) {
                case "bids":
                    payload = objectMapper.readValue(record.value(), BidFields.class);
                    break;
                case "wins":
                    payload = objectMapper.readValue(record.value(), WinFields.class);
                    break;
                case "pixels":
                    payload = objectMapper.readValue(record.value(), PixelFields.class);
                    break;
                case "clicks":
                    payload = objectMapper.readValue(record.value(), ClickFields.class);
                    break;
                default:
                    log.warn("Unexpected topic {}", topic);
                    return;
            }
            eventPublisher.publishEvent(new RtbMessageEvent<>(this, payload, topic));
        } catch (Exception e) {
            log.error("Failed to process Kafka message for topic {}: {}", topic, e.getMessage(), e);
        }
    }

    public Map<String, AtomicInteger> getSubCounter() { return subCounter; }
    public void clearSubCounter() { subCounter.clear(); }
}
