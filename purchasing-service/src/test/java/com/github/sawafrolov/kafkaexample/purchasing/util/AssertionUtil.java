package com.github.sawafrolov.kafkaexample.purchasing.util;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AssertionUtil {

    public static void assertEqualsForLocalDateTime(LocalDateTime expected, LocalDateTime actual) {
        assertEqualsForLocalDateTime(expected, actual, ChronoUnit.MILLIS);
    }

    public static void assertEqualsForLocalDateTime(LocalDateTime expected, LocalDateTime actual, ChronoUnit chronoUnit) {
        assertEquals(expected.truncatedTo(chronoUnit), actual.truncatedTo(chronoUnit));
    }
}
