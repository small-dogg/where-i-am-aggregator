package com.smalldogg.whereiamaggregator.event.location.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class LocationWindowAgg {

    double sumLatitude;
    double sumLongitude;
    long count;
    LocalDateTime startDateTime;
    LocalDateTime endDateTime;

    public static LocationWindowAgg init() {
        return new LocationWindowAgg(0.0, 0.0, 0L, null, null);
    }

    public LocationWindowAgg add(UserLocationEvent e, LocalDateTime createdAt) {
        this.sumLatitude += (e.latitude() != null ? e.latitude() : 0.0);
        this.sumLongitude += (e.longitude() != null ? e.longitude() : 0.0);
        count++;

        if (startDateTime == null) this.startDateTime = createdAt;
        else this.startDateTime = createdAt.isBefore(this.startDateTime) ? createdAt : this.startDateTime;

        if (endDateTime == null) this.endDateTime = createdAt;
        else this.endDateTime = createdAt.isAfter(this.endDateTime) ? createdAt : this.endDateTime;

        return this;
    }

    public double avgLatitude() {
        return count == 0 ? 0.0 : sumLatitude / count;
    }

    public double avgLongitude() {
        return count == 0 ? 0.0 : sumLongitude / count;
    }
}