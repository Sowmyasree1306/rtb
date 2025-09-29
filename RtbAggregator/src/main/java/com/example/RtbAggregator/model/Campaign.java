package com.example.RtbAggregator.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaigns")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {
    @Id
    private Long id;
    private String regions;
    @Column(name = "ext_line_id")
    private Long extLineId;
    @Column(name = "media_plan_id")
    private Long mediaPlanId;
    @Column(name = "client_id")
    private Long clientId;
}