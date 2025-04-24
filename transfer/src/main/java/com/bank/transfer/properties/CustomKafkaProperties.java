package com.bank.transfer.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "spring.kafka")
public class CustomKafkaProperties {

    private String trustedPackages;

    private String bootstrapServers;

    private String autoOffsetReset;

    private String groupId;
}


