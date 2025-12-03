package gemini_lite.io;

import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ValidGeminiException;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

public class Request implements Serializable {
    private final URI uri;
    private final String message; // CRLF wrapped uri

    /**
     * Construct a Gemini Lite request from InputStream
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
            if ((curr < 0x20 || curr > 0x7E) && curr != '\r' && curr != '\n') {
                throw new ValidGeminiException(59, "Non-printable characters are not allowed");
            }

            if (curr == ' ') {
                throw new ValidGeminiException(59, "Spaces not allowed in request");
            }

            if (buffer.size() >= 1024) {
                throw new ValidGeminiException(59, "Request exceeds 1024 bytes");
            }

            if (curr == '\n') {
                if (prev != '\r'){
                    throw new ValidGeminiException(59, "Invalid line terminator: Expected CRLF");
                }

                byte[] data = buffer.toByteArray();
                String uriString = new String(data, 0, data.length - 1, StandardCharsets.UTF_8);

                if (uriString.startsWith("\uFEFF")) {
                    throw new ValidGeminiException(59, "URI MUST NOT start with Byte Order Mark");
                }

                URI uri;
                try {
                     uri = URI.create(uriString);
                } catch (IllegalArgumentException e) {
                    throw new ValidGeminiException(59,"Illegal character in URI");
                }

                validateURI(uri);

                // Normalize empty path
                if (uri.getPath() == null || uri.getPath().isEmpty()) {
                    try{
                        uri = new URI(uri.getScheme(), uri.getAuthority(), "/", uri.getQuery(), null);
                    } catch (URISyntaxException e){
                        throw new ValidGeminiException(59, "Failed to normalize URI's path");
                    }
                }
                return new Request(uri);
            }

            buffer.write(curr);
            prev = curr;
        }
        throw new ValidGeminiException(59, "Missing CRLF sequence");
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
    private static void validateURI (URI uri) throws ValidGeminiException {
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
