package gemini_lite.util;

import gemini_lite.io.exceptions.ValidGeminiException;

import java.net.URI;
import java.net.URISyntaxException;

public class RequestUtils {

    /**
     * Validates URI based on Gemini's constraints
     * <p></p>
     * 1. MUST reject requests with URI exceeding 1024 bytes.
     * 2. MUST reject request with userinfo option.
     * 3. MUST NOT send fragment as part of request.
     * 4. Ensure gemini scheme is being used.
     * @param uri URI to be validated
     */
    public static void validateURI(URI uri) throws ValidGeminiException {
        if (uri.getUserInfo() != null) {
            throw new ValidGeminiException(59, "URI must not contain userinfo");
        }
        if (uri.getFragment() != null) {
            throw new ValidGeminiException(59, "URI must not contain fragment");
        }

        if (!"gemini-lite".equalsIgnoreCase(uri.getScheme())) {
            throw new ValidGeminiException( 59, "Invalid scheme (expected gemini-lite)");
        }

        if(uri.getHost() == null ){
            throw new ValidGeminiException(59, "URI must contain host");
        }

        String authority = uri.getAuthority();
        if (authority != null && authority.contains(":")) {
            String portString = authority.substring(authority.lastIndexOf(":") + 1);

            if (!portString.isEmpty()) {
                if(!portString.matches("\\d+")) {
                    throw new ValidGeminiException(59, "Port must be integer");
                }

                int port = Integer.parseInt(portString);
                if (port < 1 || port > 65535) {
                    throw new ValidGeminiException(59, "Port number out of range");
                }
            }
        }
    }

    public static URI normalizeURI(URI oldURI) throws URISyntaxException {
        if (oldURI == null) return null;
        return new URI(
                oldURI.getScheme(),
                null,
                oldURI.getHost(),
                oldURI.getPort(),
                oldURI.getPath(),
                oldURI.getQuery(),
                null
        );
    }
}
