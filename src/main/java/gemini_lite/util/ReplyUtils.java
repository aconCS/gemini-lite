package gemini_lite.util;

import gemini_lite.io.Request;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

public class ReplyUtils {

    public static boolean isValidMimeType(String meta) {
        if (meta == null || meta.isEmpty()) return false;
        if (!meta.contains("/")) return false;

        String[] parts = meta.split(";", 2);

        String mime = parts[0].trim();
        if(!mime.contains("/")) return false;

        String[] mimeParts = mime.split("/", 2);
        if (mimeParts.length != 2) return false;

        String pattern = "[A-Za-z0-9!#$&^_.+-]+";
        if (!mimeParts[0].matches(pattern)) return false; // type
        if (!mimeParts[1].matches(pattern)) return false;

        if (parts.length > 1) {
            String params = parts[1];
            for (char c : params.toCharArray()) {
                if (c == '\r' || c == '\n') return false;
                if (c >= 0x80 && c <= 0x9F) return false;
            }
        }

        return true;
    }

    public static void validateURI(URI uri) throws IOException {
        String validURI = uri.toString() + "\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());
        Request.parse(stream);
    }
}
