package gemini_lite.util;

import gemini_lite.io.Request;
import gemini_lite.io.exceptions.InvalidGeminiException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

public class ReplyUtils {

    public static boolean isValidMimeType(String meta) {
        if (meta == null || meta.isEmpty()) return false;
        if (!meta.contains("/")) return false;

        String[] types = meta.split("\\s+");

        for (String type: types) {
            if (types.length >= 2 && !type.endsWith(";")) return false;

            String[] parts = type.split("/", 2);
            if (parts.length != 2) return false;

            if (!parts[0].matches("[a-zA-Z0-9.+-]+")) return false;
            if (!parts[1].matches("[a-zA-Z0-9.+-]+")) return false;
        }

        return true;
    }

    public static void validateURI(URI uri) throws IOException {
        String validURI = uri.toString() + "\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());
        Request.parse(stream);
    }
}
