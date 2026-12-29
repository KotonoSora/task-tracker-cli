package com.tests;

import java.util.Objects;

final class TestAssert {

    private TestAssert() {
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    message + " expected=<" + expected + "> actual=<" + actual + ">");
        }
    }

    static void assertNotEquals(Object unexpected, Object actual, String message) {
        if (Objects.equals(unexpected, actual)) {
            throw new AssertionError(
                    message + " value=<" + actual + ">");
        }
    }

    static void assertContains(String actual, String expectedPart, String message) {
        if (actual == null || !actual.contains(expectedPart)) {
            throw new AssertionError(
                    message
                            + " expected to contain=<" + expectedPart
                            + "> actual=<" + actual + ">");
        }
    }

    static void assertNotContains(String actual, String unexpectedPart, String message) {
        if (actual != null && actual.contains(unexpectedPart)) {
            throw new AssertionError(
                    message
                            + " expected not to contain=<" + unexpectedPart
                            + "> actual=<" + actual + ">");
        }
    }

    static <T extends Throwable> T assertThrows(
            Class<T> expected,
            ThrowingRunnable action,
            String message) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return expected.cast(actual);
            }

            throw new AssertionError(
                    message + " expected " + expected.getName()
                            + " but got " + actual.getClass().getName()
                            + ": " + actual.getMessage(),
                    actual);
        }

        throw new AssertionError(
                message + " expected " + expected.getName()
                        + " but nothing was thrown");
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }
}
