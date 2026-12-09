package com.destroystokyo.paper.exception;

/**
 * Wrapper exception for all exceptions that are thrown by the server.
 */
public class ServerException extends Exception {

    public ServerException(String message) {
        super(message);
    }

    public ServerException(String message, Throwable cause) {
        super(message, cause);
    }

    public ServerException(Throwable cause) {
        super(cause);
    }

    protected ServerException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    private boolean floriumReusable;
    private boolean floriumCauseMessage;
    private String floriumMessage;
    private Throwable floriumCause;

    /** Updates a stackless notification wrapper without mutating Throwable internals. */
    @org.jetbrains.annotations.ApiStatus.Internal
    protected final void floriumResetMessage(String message, Throwable cause, boolean causeMessage) {
        this.floriumReusable = true;
        this.floriumMessage = message;
        this.floriumCause = cause;
        this.floriumCauseMessage = causeMessage;
    }

    @Override
    public @org.jetbrains.annotations.Nullable String getMessage() {
        if (!this.floriumReusable) return super.getMessage();
        return this.floriumCauseMessage && this.floriumCause != null ? this.floriumCause.toString() : this.floriumMessage;
    }

    @Override
    public synchronized @org.jetbrains.annotations.Nullable Throwable getCause() {
        return this.floriumReusable ? this.floriumCause : super.getCause();
    }
}
