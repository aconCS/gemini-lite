package gemini_lite.util;

public class ReplyUtils {

    public static boolean isValidMimeType(String meta) {
        if (meta == null || meta.isEmpty()) return false;
        if (!meta.contains("/")) return false;

        String[] parts = meta.split("/", 2);
        if (parts.length != 2) return false;

        if (!parts[0].matches("[a-zA-Z0-9.+-]+")) return false;
        if (!parts[1].matches("[a-zA-Z0-9.+-]+")) return false;

        return true;
    }
}
