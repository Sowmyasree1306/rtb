package com.example.nobidagg.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReasonsFields {
    private String campaign;
    private String creative;
    private String exchange;
    private String reason;
    private Long reasoncount;
    private Long timestamp;
}