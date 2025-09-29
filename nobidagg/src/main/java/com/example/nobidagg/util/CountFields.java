package com.example.nobidagg.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountFields {
    private transient ReentrantLock lock = new ReentrantLock();
    private AtomicLong count = new AtomicLong(0);
    private long intervalTs;
    private LocalDateTime intervalTm;
}