package net.whispersoflore.wolbuild.storage;

/**
 * Unchecked wrapper for storage failures (ADR-008: storage providers own
 * persistence and transactions). Callers above the storage boundary handle
 * one exception type instead of {@code java.sql.SQLException} leaking
 * upward through repository contracts.
 */
public final class StorageException extends RuntimeException {

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public StorageException(String message) {
        super(message);
    }
}
