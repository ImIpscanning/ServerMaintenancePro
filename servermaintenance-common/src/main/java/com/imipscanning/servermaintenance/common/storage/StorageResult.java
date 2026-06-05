package com.imipscanning.servermaintenance.common.storage;

public record StorageResult(boolean success, String message, Throwable error) {
    public static StorageResult ok(String message) {
        return new StorageResult(true, message, null);
    }

    public static StorageResult fail(String message, Throwable error) {
        return new StorageResult(false, message, error);
    }
}
