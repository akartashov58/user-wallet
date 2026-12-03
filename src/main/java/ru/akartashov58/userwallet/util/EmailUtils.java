package ru.akartashov58.userwallet.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class EmailUtils {

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
