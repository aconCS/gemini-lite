package gemini_lite.io.exceptions;

import java.io.IOException;

public class ValidGeminiException extends IOException {
    private final int statusCode;

    public ValidGeminiException(int errorCode, String message) {
        super(message);
        this.statusCode = errorCode;
    }

    public int getStatusCode() {
        return this.statusCode;
    }
}
