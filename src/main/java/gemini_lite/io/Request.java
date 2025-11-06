package gemini_lite.io;

import gemini_lite.io.exceptions.GeminiException;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

public class Request implements Serializable {
    private final URI uri;
    private final String message; // CRLF wrapped uri

    /**
     * Construct a Gemini Lite request from InputStream
     * Constraints:
     * <p></p>
     * 1. MUST reject requests with URI exceeding 1024 bytes.
     * 2. MUST reject request with userinfo option.
     * 3. MUST NOT send fragment as part of request
     * @param uri
     *
     */
    public Request(URI uri){
        this.uri = uri;
        this.message = uri.toString() + "\r\n";
    }

    /**
     * Parse InputStream to a Request object
     * 1. MUST treat empty path the same as "/"
     * 2. MUST be smaller than 1024 bytes
     */
    public static Request parse(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int prev = -1;
        int curr;

        while ((curr = in.read()) != -1) {
            if (prev == '\r' && curr == '\n') {
                // Prevents writing CRLF to buffer
                byte[] data = buffer.toByteArray();
                String uriString = new String(data, 0, data.length - 1, StandardCharsets.UTF_8);

                URI uri = URI.create(uriString);
                validateURI(uri);

                // Normalize empty path
                if (uri.getPath() == null || uri.getPath().isEmpty()) {
                    try{
                        uri = new URI(uri.getScheme(), uri.getAuthority(), "/", uri.getQuery(), null);
                    } catch (URISyntaxException e){
                        throw new GeminiException(59, "Failed to normalize URI's path");
                    }
                }

                return new Request(uri);
            }

            buffer.write(curr);
            prev = curr;

            // Ensure URI is smalled than 1024 bytes
            if (buffer.size() > 1024) {
                throw new GeminiException(59, "Request exceeds 1024 bytes");
            }
        }
        throw new GeminiException(59, "Missing CRLF sequence");
    }


    /**
     * Validates URI based on Gemini's constraints
     * <p></p>
     * 1. MUST reject requests with URI exceeding 1024 bytes.
     * 2. MUST reject request with userinfo option.
     * 3. MUST NOT send fragment as part of request.
     * 4. Ensure gemini scheme is being used.
     * @param uri URI to be validated
     */
    private static void validateURI (URI uri) throws GeminiException {
        if (uri.getUserInfo() != null) {
            throw new GeminiException(59, "URI must not contain userinfo");
        }
        if (uri.getFragment() != null) {
            throw new GeminiException(59, "URI must not contain fragment");
        }

        if (!"gemini-lite".equalsIgnoreCase(uri.getScheme())) {
            throw new GeminiException(59, "Invalid scheme (expected gemini-lite)");
        }
    }

    // Return absolute URI
    public URI getUri() {
        return uri;
    }

    // Write message to provided OutputStream
    public void format(OutputStream out) throws IOException {
        out.write(message.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    // Return request as a string (CRLF included)
    public String toString() {
        return message;
    }

}
