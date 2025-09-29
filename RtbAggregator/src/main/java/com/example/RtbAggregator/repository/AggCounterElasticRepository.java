package com.example.RtbAggregator.repository;

import com.example.RtbAggregator.model.AggCounter;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AggCounterElasticRepository extends ElasticsearchRepository<AggCounter, String> {
}