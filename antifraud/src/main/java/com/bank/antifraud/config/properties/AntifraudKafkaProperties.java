package com.bank.antifraud.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "spring.kafka")
public class AntifraudKafkaProperties {

    private Integer retries;
    private String bootstrapServers;
    private String groupIdConfig;
    private String trustedPackages;
    private Integer maxPollRecords;
    private String autoOffsetResetConfig;
    private String acksConfig;
}
