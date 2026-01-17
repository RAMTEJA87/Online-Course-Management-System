package com.college.erp.exception;

/**
 * Application-specific exception for database and JDBC failures.
 * Wraps low-level SQLExceptions without exposing sensitive details to end users.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
