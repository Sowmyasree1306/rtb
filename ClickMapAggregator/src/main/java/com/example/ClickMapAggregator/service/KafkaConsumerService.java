package com.example.ClickMapAggregator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.ClickMapAggregator.model.ClickEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaConsumerService {

    private final AggregationService aggregationService;
    private final ObjectMapper objectMapper;

    public KafkaConsumerService(AggregationService aggregationService, ObjectMapper objectMapper) {
        this.aggregationService = aggregationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "clicks", groupId = "${spring.kafka.consumer.group-id}")
    public void listenClicks(ConsumerRecord<String, String> record) {
        log.debug("Received Kafka message: Topic={}, Partition={}, Offset={}, Key={}, Value={}",
                record.topic(), record.partition(), record.offset(), record.key(), record.value());

        try {
            ClickEvent clickEvent = objectMapper.readValue(record.value(), ClickEvent.class);
            aggregationService.addClickCount(clickEvent);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse click event JSON: {}", record.value(), e);
        } catch (Exception e) {
            log.error("Error processing click event: {}", record.value(), e);
        }
    }
}