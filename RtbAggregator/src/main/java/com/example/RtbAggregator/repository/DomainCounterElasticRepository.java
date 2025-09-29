package com.example.RtbAggregator.repository;


import com.example.RtbAggregator.model.DomainCounter;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DomainCounterElasticRepository extends ElasticsearchRepository<DomainCounter, String> {
}