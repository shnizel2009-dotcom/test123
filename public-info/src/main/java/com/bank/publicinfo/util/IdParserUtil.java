package com.bank.publicinfo.util;

public class IdParserUtil {

    public static Long parseId(String message, String label) {
        try {
            String idString = message.replaceFirst(label + ":", "");
            return Long.valueOf(idString.split(":")[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + label + " id: " + message, e);
        }
    }
}
