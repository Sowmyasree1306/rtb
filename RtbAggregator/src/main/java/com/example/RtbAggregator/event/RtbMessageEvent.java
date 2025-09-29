package com.example.RtbAggregator.event;

import com.example.RtbAggregator.model.BidFields;
import com.example.RtbAggregator.model.WinFields;
import com.example.RtbAggregator.model.PixelFields;
import com.example.RtbAggregator.model.ClickFields;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RtbMessageEvent<T> extends ApplicationEvent {
    private final T payload;
    private final String topic;

    public RtbMessageEvent(Object source, T payload, String topic) {
        super(source);
        this.payload = payload;
        this.topic = topic;
    }
}
