package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.spike.SpikeDetector;
import io.github.xoage.steamtracker.spike.SpikeProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Собирает детектор из настроек steam.spike.*/
@Configuration
@EnableConfigurationProperties(SpikeProperties.class)
public class SpikeDetectionConfig {

    @Bean
    SpikeDetector spikeDetector(SpikeProperties props) {
        return new SpikeDetector(props.settings());
    }
}

