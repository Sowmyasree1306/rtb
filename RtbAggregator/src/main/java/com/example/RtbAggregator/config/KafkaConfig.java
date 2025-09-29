package com.example.RtbAggregator.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {


    @Bean
    public NewTopic bidsTopic() {
        return TopicBuilder.name("bids")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic winsTopic() {
        return TopicBuilder.name("wins")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic pixelsTopic() {
        return TopicBuilder.name("pixels")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic clicksTopic() {
        return TopicBuilder.name("clicks")
                .partitions(1)
                .replicas(1)
                .build();
    }
}