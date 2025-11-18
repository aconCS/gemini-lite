package gemini_lite.io.exceptions;

import java.io.IOException;

public class GeminiSyntaxException extends IOException {
    private final int statusCode;

    public GeminiSyntaxException(int errorCode, String message) {
        super(message);
        this.statusCode = errorCode;
    }

    public GeminiSyntaxException(String message) {
        super(message);
        this.statusCode = -1;
    }

    public int getStatusCode() { return statusCode; }
}
