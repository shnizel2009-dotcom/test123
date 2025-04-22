package com.bank.publicinfo.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaTopicConfigTest {
    @Test
    void allTopicsBeansCreated() {
        KafkaTopicConfig config = new KafkaTopicConfig();
        assertNotNull(config.createBankTopic());
        assertNotNull(config.updateBankTopic());
        assertNotNull(config.deleteBankTopic());
        assertNotNull(config.getBankTopic());
        assertNotNull(config.createBranchTopic());
        assertNotNull(config.updateBranchTopic());
        assertNotNull(config.deleteBranchTopic());
        assertNotNull(config.getBranchTopic());
        assertNotNull(config.createAtmTopic());
        assertNotNull(config.updateAtmTopic());
        assertNotNull(config.deleteAtmTopic());
        assertNotNull(config.getAtmTopic());
        assertNotNull(config.createCertificateTopic());
        assertNotNull(config.updateCertificateTopic());
        assertNotNull(config.deleteCertificateTopic());
        assertNotNull(config.getCertificateTopic());
        assertNotNull(config.createLicenseTopic());
        assertNotNull(config.updateLicenseTopic());
        assertNotNull(config.deleteLicenseTopic());
        assertNotNull(config.getLicenseTopic());
    }
}
