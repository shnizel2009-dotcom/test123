package com.bank.publicinfo.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdParserUtilTest {

    @Test
    void parseId_validMessage_returnsId() {
        String message = "atmId:123:extra";
        Long result = IdParserUtil.parseId(message, "atmId");
        assertEquals(123L, result);
    }

    @Test
    void parseId_validMessageWithSpaces_returnsId() {
        String message = "branchId:456:";
        Long result = IdParserUtil.parseId(message, "branchId");
        assertEquals(456L, result);
    }

    @Test
    void parseId_invalidNumber_throwsException() {
        String message = "atmId:abc:extra";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> IdParserUtil.parseId(message, "atmId"));
        assertTrue(ex.getMessage().contains("Invalid atmId id"));
    }

    @Test
    void parseId_missingLabel_throwsException() {
        String message = "wrongLabel:789";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> IdParserUtil.parseId(message, "atmId"));
        assertTrue(ex.getMessage().contains("Invalid atmId id"));
    }

    @Test
    void parseId_emptyString_throwsException() {
        String message = "";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> IdParserUtil.parseId(message, "atmId"));
        assertTrue(ex.getMessage().contains("Invalid atmId id"));
    }
}
