package com.example.ClickMapAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;
import java.util.List;

@Document(indexName = "#{@esAggIndex}")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedClickMap {
    @Id
    private String id;
    private Long campaignId;
    private Long creativeId;
    private String adType;
    private String interval;
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime dbTimestamp;
    private Integer width;
    private Integer height;
    private Integer gridSize;
    private List<Integer> values;
}