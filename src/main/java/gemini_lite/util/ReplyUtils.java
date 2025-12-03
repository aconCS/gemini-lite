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
        if (!mimeParts[0].matches(pattern) || mimeParts[0].isEmpty()) return false; // type
        if (!mimeParts[1].matches(pattern) || mimeParts[1].isEmpty()) return false;

        if (parts.length > 1) {
            String[] params = parts[1].split(";");

            for (String param : params) {
                param = param.trim();
                if(param.isEmpty()) return false;

                String[] keyValue = param.split("=", 2);
                if (keyValue.length != 2) return false;

                String key = keyValue[0].trim();
                String value = keyValue[1].trim();

                if (key.isEmpty() || value.isEmpty()) return false;

                if (!key.matches(pattern)) return false;

                if (value.startsWith("\"") && value.endsWith("\"")) {
                    String inner = value.substring(1, value.length()-1);
                    if (inner.contains("\"")) return false;
                } else {
                    if (!value.matches(pattern)) return false;
                }
            }
        }
        return true;
    }

    public static void validateURI(URI uri) throws IOException {
        String validURI = uri.toString() + "\r\n";
        InputStream stream = new ByteArrayInputStream(validURI.getBytes());
        Request.parse(stream);
    }

    public static boolean isControlCharacter(int b) {
        return ((b >= 0x00 && b <= 0x1F) || b == 0x7F)
                && b != '\r' && b != '\n';
    }
}
