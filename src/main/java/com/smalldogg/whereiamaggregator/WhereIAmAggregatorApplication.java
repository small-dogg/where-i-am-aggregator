package com.smalldogg.whereiamaggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafkaStreams;

@EnableKafkaStreams
@SpringBootApplication
public class WhereIAmAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhereIAmAggregatorApplication.class, args);
    }

}
