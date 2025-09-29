package com.example.nobidagg.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class RecordKey {
    private String campaignID;
    private String creativeID;
    private String reason;
    private String intervalStr;
    private String intervalTs;
}