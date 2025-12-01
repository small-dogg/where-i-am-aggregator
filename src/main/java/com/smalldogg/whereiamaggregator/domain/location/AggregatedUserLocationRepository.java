package com.smalldogg.whereiamaggregator.domain.location;

import com.smalldogg.whereiamaggregator.domain.location.entity.AggregatedUserLocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AggregatedUserLocationRepository extends JpaRepository<AggregatedUserLocation, Long> {
}
