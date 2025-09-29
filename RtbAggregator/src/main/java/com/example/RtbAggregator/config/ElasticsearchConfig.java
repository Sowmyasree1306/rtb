package com.example.RtbAggregator.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.rtb4free.rtbaggregator.repository")
public class ElasticsearchConfig {

    @Value("${spring.elasticsearch.uris:http://localhost:9200}")
    private String elasticsearchUris;

    @Value("${app.esAggIndex:agg_index}")
    private String esAggIndex;

    @Value("${app.esAggDomainIndex:agg_domain_index}")
    private String esAggDomainIndex;

    @Bean
    public ClientConfiguration clientConfiguration() {
        return ClientConfiguration.builder()
                .connectedTo(elasticsearchUris.split(","))
                .withConnectTimeout(5_000)
                .withSocketTimeout(3_000)
                .build();
    }

    @Bean
    public String esAggIndex() {
        return esAggIndex;
    }

    @Bean
    public String esAggDomainIndex() {
        return esAggDomainIndex;
    }
}