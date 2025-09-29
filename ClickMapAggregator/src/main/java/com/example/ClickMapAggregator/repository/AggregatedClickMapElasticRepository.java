package com.example.ClickMapAggregator.repository;

import com.example.ClickMapAggregator.model.AggregatedClickMap;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AggregatedClickMapElasticRepository extends ElasticsearchRepository<AggregatedClickMap, String> {
}