package com.smalldogg.whereiamaggregator.event.location.model;

import java.time.LocalDateTime;

public record UserLocationEvent(
        Long seq,
        Long userSeq,
        Double latitude,
        Double longitude,
        LocalDateTime createdAt
) {
}
