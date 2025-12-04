package gemini_lite.io;

import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ValidGeminiException;
import gemini_lite.io.replies.*;
import gemini_lite.util.ReplyUtils;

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
            if (ReplyUtils.isControlCharacter(curr)) {
                throw new InvalidGeminiException("Control character not allowed in header");
            }

            if (curr == '\r' && prev == ' ') {
                throw new InvalidGeminiException("Metadata and CRLF sequence must not be separated by space");
            }

            if (prev  == '\r' && curr == '\n') {
                break;
            }

            if (curr == '\n') {
                throw new InvalidGeminiException("Illegal LF sequence in header");
            }

            if (prev == '\r') {
                throw new InvalidGeminiException("Illegal CR sequence in header");
            }

            if (prev != -1) {
                headerBytes.write(prev);
            }

            prev = curr;
        }

        if (headerBytes.size() == 0) {
            throw new InvalidGeminiException("Empty header");
        }

        // Check if currByte pointer has reached EOF
        if (curr == -1){
            throw new InvalidGeminiException("Missing CRLF sequence in reply: " + headerBytes.toString(StandardCharsets.UTF_8));
        }

        // Validate Header
        String header = headerBytes.toString(StandardCharsets.UTF_8);

        if (header.startsWith("\uFEFF")) {
            throw new InvalidGeminiException("Header MUST NOT start with Byte Order Mark");
        }

        if (header.length() < 2){
            throw new InvalidGeminiException("Header is too short");
        }



        String[] parts = header.split(" ",2);

        String statusString = parts[0];
        String metadata = parts.length < 2 ?  "" : parts[1];

        if (statusString.length() != 2) {
            throw new InvalidGeminiException("Invalid status code format. Expected format (1-5 DIGIT), e.g. '20'");
        }

        int status;
        try {
             status = Integer.parseInt(statusString);
        } catch (NumberFormatException e) {
            throw new InvalidGeminiException("Invalid status code format. Expected format (1-5 DIGIT), e.g. '20'");
        }

        int category = status / 10;

        if (!header.matches("^\\d{2}(?: \\S.*)?$") && category != 1) {
            throw new InvalidGeminiException("Status and metadata MUST be seperated by ONE space");
        }

        if (metadata.isEmpty() && category != 5) {
            throw new InvalidGeminiException("Missing metadata in reply");
        }

        for (char c : metadata.toCharArray()) {
            if (c >= 0x80 && c <= 0x9F) {
                throw new InvalidGeminiException("C1 control character not allowed in metadata");
            }
        }


        if (metadata.getBytes().length > 1024) {
            throw new InvalidGeminiException("Reply metadata must not exceed 1024 bytes");
        }


        ByteArrayOutputStream bodyBytes = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while ((n = in.read(buf)) != -1) {
            bodyBytes.write(buf, 0, n);
        }

        byte[] bodyArray;
        bodyArray = bodyBytes.toByteArray();

        if (category == 2 && !ReplyUtils.isValidMimeType(metadata)) {
            throw new InvalidGeminiException("Reply mimetype is malformed");
        }

        if (category != 2 && bodyArray.length!=0) {
            throw new InvalidGeminiException("Body included in a non-success reply");
        }

        return switch (category) {
            case 1 -> new InputReply(status, metadata);
            case 2 -> new SuccessReply(status, metadata, bodyArray);
            case 3 -> new RedirectReply(status, metadata);
            case 4 -> new TempFailReply(status, metadata);
            case 5 -> new PermFailReply(status, metadata);
            default -> throw new InvalidGeminiException("Unknown status code: " + status);
        };
    }

    protected void writeHeader(OutputStream out) throws IOException {
        String normalizedMeta = (meta != null ? meta : "")
                .replace("\r", " ")
                .replace("\n", "");
        String header = status + " " + normalizedMeta + "\r\n";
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