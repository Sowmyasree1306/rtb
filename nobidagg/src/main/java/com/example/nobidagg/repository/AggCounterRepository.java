package com.example.nobidagg.repository;

import com.example.nobidagg.document.AggCounter;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AggCounterRepository extends ElasticsearchRepository<AggCounter, String> {
}