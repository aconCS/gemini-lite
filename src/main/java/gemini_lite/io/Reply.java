package gemini_lite.io;

import gemini_lite.io.exceptions.GeminiException;
import gemini_lite.io.replies.*;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public abstract class Reply {
    protected final int status;
    protected final String meta;

    public Reply(int status, String meta) {
        this.status = status;
        this.meta = meta;
    }

    /**
     * ERROR HANDLING: <br>
     * 1. Header.length() < 2 <br>
     * 2. Status code not known <br>
     * 3. MUST NOT begin with the Byte Order Mark U+FEFF
     * @param in
     * @return Reply containing status + meta + body(if status = 20)
     * @throws IOException
     */
    public static Reply parse(InputStream in) throws IOException, URISyntaxException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int prev = -1;
        int curr;

        while ((curr = in.read()) != -1) {
            if (prev == '\r' && curr == '\n') {
                // Prevents writing CRLF to buffer
                break;
            }
            buffer.write(curr);
            prev = curr;
        }
        // Check if curr pointer has reached EOF
        if (curr == -1){
            throw new GeminiException(59, "Missing CRLF sequence");
        }

        String header = buffer.toString(StandardCharsets.UTF_8);
        if (header == null ||  header.length() < 2){
            throw new GeminiException(59, "Header is too short");
        }

        if (header.charAt(0) == '\uFEFF') {
            throw new GeminiException(59, "Header MUST NOT start with Byte Order Mark");
        }

        String[] parts = header.split(" ",2);
        if (parts.length < 2) {
            throw new GeminiException(59, "Missing metadata in header");
        }
        String metadata = parts[1];

        int status;
        try {
            status = Integer.parseInt(header.substring(0,2));
        } catch (NumberFormatException e) {
            throw new GeminiException(59, "Invalid status code format. Expected format (1-6 DIGIT), e.g. '20'");
        }

        int category = status / 10;

        ByteArrayOutputStream bodyBuffer = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while ((n = in.read(buf)) != -1) {
            bodyBuffer.write(buf, 0, n);
        }

        String body = bodyBuffer.toString(StandardCharsets.UTF_8);

        return switch (category) {
            case 1 -> new InputReply(status, metadata);
            case 2 -> new SuccessReply(status, metadata, body);
            case 3 -> new RedirectReply(status, metadata);
            case 4 -> new TempFailReply(status, metadata);
            case 5 -> new PermFailReply(status, metadata);
            case 6 -> new AuthReply(status, metadata);
            default -> throw new GeminiException(50, "Unknown status code: " + status);
        };
    }

    // Getter methods
    public int getStatus() { return status; }
    public String getMeta() { return meta; }

    public abstract void format(OutputStream out) throws IOException;

    // TODO: Decide how the state will be passed to the handle method
    public abstract void handle(String state);
}