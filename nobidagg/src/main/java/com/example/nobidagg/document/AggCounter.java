package com.example.nobidagg.document;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Data
@Document(indexName = "reasonsagg-#{T(java.time.LocalDate).now().format(T(java.time.format.DateTimeFormatter).ofPattern(\"yyyy.MM.dd\"))}")
public class AggCounter {
    @Id
    private String id;

    @Field(type = FieldType.Long, name = "campaignId")
    private Long campaignId;

    @Field(type = FieldType.Keyword, name = "creativeId")
    private String creativeId;

    @Field(type = FieldType.Long, name = "extCreativeId")
    private Long extCreativeId;

    @Field(type = FieldType.Long, name = "extLineId")
    private Long extLineId;

    @Field(type = FieldType.Keyword, name = "interval")
    private String interval;

    @Field(type = FieldType.Long, name = "mediaPlanId")
    private Long mediaPlanId;

    @Field(type = FieldType.Keyword, name = "region")
    private String region;

    @Field(type = FieldType.Long, name = "clientId")
    private Long clientId;

    @Field(type = FieldType.Date, name = "timestamp")
    private LocalDateTime timestamp;

    @Field(type = FieldType.Date, name = "dbTimestamp")
    private LocalDateTime dbTimestamp;

    @Field(type = FieldType.Keyword, name = "reason")
    private String reason;

    @Field(type = FieldType.Long, name = "nobid_reason_count")
    private Long count;

    public void generateId(String campaignId, String creativeId, String reason, String intervalStr, String intervalTs) {
        String[] recids = {campaignId, creativeId, reason, intervalStr, intervalTs};
        this.id = String.join("_", recids) + "_" + LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
    }

    public static String getDailyIndexName(String baseIndexName) {
        return String.format("%s-%s", baseIndexName, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd")));
    }
}