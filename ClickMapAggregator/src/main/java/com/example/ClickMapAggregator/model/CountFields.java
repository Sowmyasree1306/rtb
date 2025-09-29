package com.example.ClickMapAggregator.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountFields {
    private AtomicLong count = new AtomicLong(0);
    private Long intervalTs;
    private LocalDateTime intervalTm;
    public void increment() {
        this.count.incrementAndGet();
    }
}