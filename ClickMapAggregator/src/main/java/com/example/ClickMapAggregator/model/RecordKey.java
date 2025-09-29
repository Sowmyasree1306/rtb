package com.example.ClickMapAggregator.model;

import jdk.jfr.DataAmount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class RecordKey {
    private Long campaignId;
    private Long creativeId;
    private String intervalStr;
    private String intervalTs;
}
