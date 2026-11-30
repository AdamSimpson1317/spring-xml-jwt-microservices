package com.example.service_a.config;

import com.example.service_a.service.Sleeper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SleeperConfig {

    @Bean
    public Sleeper sleeper() {
        return Thread::sleep;
    }
}
