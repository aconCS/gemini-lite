package gemini_lite.io;

import gemini_lite.engine.states.ClientState;
import gemini_lite.io.exceptions.GeminiSyntaxException;
import gemini_lite.io.replies.*;

import java.io.*;
import java.net.URISyntaxException;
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
        int prevByte = -1;
        int currByte;

        while ((currByte = in.read()) != -1) {
            if (prevByte == '\r' && currByte == '\n') {
                // Prevents writing CRLF to headerBytes
                break;
            }
            headerBytes.write(currByte);
            prevByte = currByte;
        }

        // Check if currByte pointer has reached EOF
        if (currByte == -1){
            throw new GeminiSyntaxException(59, "Missing CRLF sequence");
        }

        String header = headerBytes.toString(StandardCharsets.UTF_8);
        if (header == null ||  header.length() < 2){
            throw new GeminiSyntaxException(59, "Header is too short");
        }

        if (header.charAt(0) == '\uFEFF') {
            throw new GeminiSyntaxException(59, "Header MUST NOT start with Byte Order Mark");
        }

        String[] parts = header.split(" ",2);
        if (parts.length < 2) {
            throw new GeminiSyntaxException(59, "Missing metadata in header");
        }
        String metadata = parts[1];

        int status;
        try {
            status = Integer.parseInt(header.substring(0,2));
        } catch (NumberFormatException e) {
            throw new GeminiSyntaxException(59, "Invalid status code format. Expected format (1-6 DIGIT), e.g. '20'");
        }

        int category = status / 10;

        byte[] bodyArray = new byte[0];

        if (category == 2){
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
            default -> throw new GeminiSyntaxException(50, "Unknown status code: " + status);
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


    public abstract String toString();

    // TODO: Decide how the state will be passed to the handle method
    public abstract void handle(ClientState state);
}