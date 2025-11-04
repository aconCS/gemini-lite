package gemini_lite.io;

import java.io.Serializable;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

public class Request implements Serializable {
    private final URI uri;
    private final String message;

    /**
     * Construct a Gemini Lite request from given URL string.
     * Constraints:
     * <p></p>
     * 1. MUST reject requests with URI exceeding 1024 bytes.
     * 2. MUST reject request with userinfo option.
     * 3. MUST NOT send fragment as part of request
     * 4. MUST treat empty path the same as "/"
     * @param urlString
     */
    public Request(String urlString){
        URI tempUri;
        try {
            tempUri = new URI(urlString);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL: " + e.getMessage(), e);
        }

        // Check userinfo
        if (tempUri.getUserInfo() == null) {
            throw new IllegalArgumentException("URI MUST NOT contain userinfo");
        }

        if(tempUri.getFragment() == null) {
            throw new IllegalArgumentException("URI MUST NOT contain fragment");
        }

        String path = tempUri.getPath();
        if (path == null || path.isEmpty()) {
            path = "/";
            try{
                tempUri = new URI(
                        tempUri.getScheme(),
                        tempUri.getAuthority(),
                        path,
                        tempUri.getQuery(),
                        null
                );
            } catch(URISyntaxException e) {
                throw new IllegalArgumentException("Failed to normalize URL path");
            }
        }

        // Convert URI -> String -> Bytes
        String URIString  = tempUri.toString();
        byte[] URIBytes = URIString.getBytes();

        if(URIBytes.length > 1024) {
            throw new IllegalArgumentException("URI size must not exceed 1024 bytes, URI size: " + URIBytes.length);
        }

        this.uri = tempUri;
        this.message = tempUri + "\r\n";
    }

    // Return absolute URI
    public URI getUri() {
        return uri;
    }

    // Return request in Bytes for transport
    public byte[] getBytes() {
        return message.getBytes(StandardCharsets.UTF_8);
    }

    // Return request as a string followed by the CRLF
    public String toString() {
        return message;
    }

}
