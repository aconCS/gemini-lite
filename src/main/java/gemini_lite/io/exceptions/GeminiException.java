package gemini_lite.io.exceptions;

import java.io.IOException;

public class GeminiException extends IOException {
    private final int statusCode;

    public GeminiException(int errorCode, String message) {
        super(message);
        this.statusCode = errorCode;
    }

    public GeminiException(int errorCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = errorCode;
    }

    public int getStatusCode() { return statusCode; }
}
