package com.example.RtbAggregator.model;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

@Value
public class CountFields {
    ReentrantLock lock = new ReentrantLock();
    AtomicInteger count = new AtomicInteger(0);
    AtomicReference<Long> intervalTs = new AtomicReference<>(0L);
    AtomicReference<LocalDateTime> intervalTm = new AtomicReference<>();
    List<String> ids = new ArrayList<>();

    public void increment(String id, boolean enableAggArraySend) {
        count.incrementAndGet();
        if (enableAggArraySend && id != null) {
            lock.lock();
            try {
                ids.add(id);
            } finally {
                lock.unlock();
            }
        }
    }

    public void setIntervalInfo(Long ts, LocalDateTime tm) {
        if (ts != null) {
            intervalTs.compareAndSet(0L, ts);
        }
        if (tm != null) {
            intervalTm.compareAndSet(null, tm);
        }
    }

    public int getCount() {
        return count.get();
    }

    public Long getIntervalTsValue() {
        return intervalTs.get();
    }

    public LocalDateTime getIntervalTmValue() {
        return intervalTm.get();
    }

    public List<String> getIds() {
        return new ArrayList<>(ids);  // Return copy to prevent external mutation
    }
}
