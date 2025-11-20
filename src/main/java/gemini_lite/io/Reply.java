package gemini_lite.io;

import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.replies.*;

import java.io.*;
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
    public static Reply parse(InputStream in) throws IOException {
        ByteArrayOutputStream headerBytes = new ByteArrayOutputStream();

        int prev = -1;
        int curr;

        while ((curr = in.read()) != -1) {
            if (prev  == '\r' && curr == '\n') {
                break;
            }

            if (prev != -1) {
                headerBytes.write(prev);
            }

            prev = curr;
        }

        // Check if currByte pointer has reached EOF
        if (curr == -1){
            throw new GeminiSyntaxException("Missing CRLF sequence in reply: " + headerBytes.toString(StandardCharsets.UTF_8));
        }

        if (headerBytes.size() == 0) {
            throw new GeminiSyntaxException("Empty header");
        }

        // Validate Header
        String header = headerBytes.toString(StandardCharsets.UTF_8);

        if (header.startsWith("\uFEFF")) {
            throw new GeminiSyntaxException("Header MUST NOT start with Byte Order Mark");
        }

        if (header.length() < 2){
            throw new GeminiSyntaxException("Header is too short");
        }

        String[] parts = header.split("\\s+",2);

        if (parts.length < 2) {
            throw new GeminiSyntaxException(51, "Missing metadata in header");
        }

        String statusString = parts[0];
        String metadata = parts[1];

        if (statusString.length() != 2) {
            throw new GeminiSyntaxException("Invalid status code format. Expected format (1-5 DIGIT), e.g. '20'");
        }

        int status = Integer.parseInt(statusString);
        int category = status / 10;

        byte[] bodyArray = new byte[0];

        if (category == 1) {
            if (metadata == null || metadata.isEmpty()) {
                throw new GeminiSyntaxException("Missing prompt in input reply");
            }
        }

        if (category == 2){
            if (metadata == null || metadata.isEmpty()) {
                throw new GeminiSyntaxException("Missing mimetype in success reply");
            }

            ByteArrayOutputStream bodyBytes = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                bodyBytes.write(buf, 0, n);
            }
            bodyArray = bodyBytes.toByteArray();
        }

        return switch (category) {
            case 1 -> new InputReply(status, metadata);
            case 2 -> new SuccessReply(status, metadata, bodyArray);
            case 3 -> new RedirectReply(status, metadata);
            case 4 -> new TempFailReply(status, metadata);
            case 5 -> new PermFailReply(status, metadata);
            default -> throw new GeminiSyntaxException("Unknown status code: " + status);
        };
    }

    protected void writeHeader(OutputStream out) throws IOException {
        String header = status + " " + (meta != null ? meta : "") + "\r\n";
        System.out.println("Sending header bytes: " + header);
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }


    // Getter methods
    public int getStatus() { return status; }
    public String getMeta() { return meta; }

    public abstract void format(OutputStream out) throws IOException;


    public String toString(){
        return status + " " + meta + "\r\n";
    }
}