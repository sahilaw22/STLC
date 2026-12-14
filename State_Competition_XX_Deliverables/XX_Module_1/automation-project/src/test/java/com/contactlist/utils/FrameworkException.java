package com.contactlist.utils;

/**
 * Unchecked framework exception used to surface contextual failures across
 * configuration loading, WebDriver lifecycle, test data parsing, and page interactions.
 */
public class FrameworkException extends RuntimeException {

    /**
     * Creates a framework exception with a descriptive context message.
     *
     * @param message failure context description
     */
    public FrameworkException(String message) {
        super(message);
    }

    /**
     * Creates a framework exception wrapping an underlying cause.
     *
     * @param message failure context description
     * @param cause   root exception
     */
    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
