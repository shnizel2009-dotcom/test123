package com.bank.transfer.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "kafka.topics")
public class TopicsProperties {
    private String transferAccount;
    private String transferCard;
    private String transferPhone;
    private String suspiciousCreate;
    private String suspiciousUpdate;
    private String requestTransfer;
    private String audit;
}
