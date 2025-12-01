package com.smalldogg.whereiamaggregator.event.location;

import com.smalldogg.whereiamaggregator.domain.location.AggregatedUserLocationRepository;
import com.smalldogg.whereiamaggregator.domain.location.entity.AggregatedUserLocation;
import com.smalldogg.whereiamaggregator.event.location.model.LocationWindowAgg;
import com.smalldogg.whereiamaggregator.event.location.model.UserLocationEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

import java.time.Duration;

@RequiredArgsConstructor
@Configuration
public class UserLocationAggregationTopology {

    private final AggregatedUserLocationRepository repository;

    @Bean
    public KStream<String, UserLocationEvent> kStream(StreamsBuilder builder) {

        Serde<UserLocationEvent> userLocationEventSerde = new JacksonJsonSerde<>(UserLocationEvent.class);
        Serde<LocationWindowAgg> aggSerde = new JacksonJsonSerde<>(LocationWindowAgg.class);

        KStream<String, UserLocationEvent> stream = builder.stream("location-events", Consumed.with(Serdes.String(), userLocationEventSerde));

        TimeWindows windows = TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(10));

        KTable<Windowed<String>, LocationWindowAgg> aggKTable = stream
                .groupByKey(Grouped.with(Serdes.String(), userLocationEventSerde))
                .windowedBy(windows)
                .aggregate(
                        LocationWindowAgg::init,
                        (key, value, agg) -> agg.add(value, value.createdAt()),
                        Materialized.with(Serdes.String(), aggSerde)
                );

        aggKTable.toStream()
                .foreach((windowedKey, agg) -> {
                    Long userSeq = Long.valueOf(windowedKey.key());
                    AggregatedUserLocation aggregatedUserLocation = new AggregatedUserLocation();
                    aggregatedUserLocation.setUserSeq(userSeq);
                    aggregatedUserLocation.setLatitude(agg.avgLatitude());
                    aggregatedUserLocation.setLongitude(agg.avgLongitude());
                    aggregatedUserLocation.setStartDateTime(agg.getStartDateTime());
                    aggregatedUserLocation.setEndDateTime(agg.getEndDateTime());

                    repository.save(aggregatedUserLocation);
        });

        return stream;
    }
}
