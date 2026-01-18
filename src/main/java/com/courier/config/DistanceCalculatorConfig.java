package com.courier.config;

import com.courier.service.distance.DistanceCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Map;

@Configuration
public class DistanceCalculatorConfig {

    @Bean
    @Primary
    public DistanceCalculator distanceCalculator(
            Map<String, DistanceCalculator> calculators,
            @Value("${distance.calculator:haversine}") String calculatorType) {
        return calculators.getOrDefault(calculatorType, calculators.get("haversine"));
    }
}
