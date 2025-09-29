package com.example.ClickMapAggregator.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.consumer.auto-offset-reset:earliest}")
    private String offsetResetType;
    @Bean
    public NewTopic clicksTopic() {
        return TopicBuilder.name("clicks")
                .partitions(6)
                .replicas(1)
                .build();
    }

}