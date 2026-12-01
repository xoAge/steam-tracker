package io.github.xoage.steamtracker.config;

import io.github.xoage.steamtracker.discount.DiscountDetector;
import io.github.xoage.steamtracker.discount.DiscountProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Собирает детектор скидок из настроек steam.discount. */
@Configuration
@EnableConfigurationProperties(DiscountProperties.class)
public class DiscountConfig {

    @Bean
    DiscountDetector discountDetector(DiscountProperties props) {
        return new DiscountDetector(props.minPercent());
    }
}