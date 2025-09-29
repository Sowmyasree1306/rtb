package com.example.RtbAggregator.model;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.DoubleAdder;


@Value
public class SumFields {
    DoubleAdder sum = new DoubleAdder();
    AtomicReference<Long> intervalTs = new AtomicReference<>(0L);
    AtomicReference<LocalDateTime> intervalTm = new AtomicReference<>();

    public void add(Double value) {
        if (value != null) {
            sum.add(value);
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

    public double getSum() {
        return sum.sum();
    }


    public Long getIntervalTsValue() {
        return intervalTs.get();
    }

    public LocalDateTime getIntervalTmValue() {
        return intervalTm.get();
    }
}
