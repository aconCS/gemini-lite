package gemini_lite.io.exceptions;

import java.io.IOException;

public class InvalidGeminiException extends IOException {
    public InvalidGeminiException(String message) {
        super(message);
    }
}
