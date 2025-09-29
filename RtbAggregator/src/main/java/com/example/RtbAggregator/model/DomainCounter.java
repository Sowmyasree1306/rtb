package com.example.RtbAggregator.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

@Document(indexName = "#{@esAggDomainIndex}")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DomainCounter {
    @Id
    private String id;

    @Field(type = FieldType.Long)
    private Long campaignId;
    @Field(type = FieldType.Keyword)
    private String domain;
    @Field(type = FieldType.Long)
    private Long extLineId;
    @Field(type = FieldType.Keyword)
    private String interval;
    @Field(type = FieldType.Long)
    private Long mediaPlanId;
    @Field(type = FieldType.Long)
    private Long clientId;
    @Field(type = FieldType.Keyword)
    private String region;

    @Field(type = FieldType.Date, format = {DateFormat.date_hour_minute_second_millis})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;
    @Field(type = FieldType.Date, format = {DateFormat.date_hour_minute_second_millis})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime dbTimestamp;

    @Field(type = FieldType.Integer)
    private Integer wins;
    @Field(type = FieldType.Integer)
    private Integer pixels;
    @Field(type = FieldType.Integer)
    private Integer clicks;
    @Field(type = FieldType.Double)
    private Double cost;
}