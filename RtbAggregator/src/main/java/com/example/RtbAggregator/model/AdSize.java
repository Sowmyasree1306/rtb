package com.example.RtbAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdSize {
    private String adType;
    private Long extCreativeId;
    private String widthHeightList;
}