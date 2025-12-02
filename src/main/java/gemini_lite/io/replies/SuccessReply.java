package gemini_lite.io.replies;

import gemini_lite.io.Reply;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class SuccessReply extends Reply {
    private final byte[] body;

    public SuccessReply(int status, String mime, byte[] body){
        super(status, mime);
        this.body = body;
    }

    @Override
    public void format(OutputStream out) throws IOException {
        writeHeader(out);
        if (body != null && body.length > 0){
            for (byte b : body) {
                if (b == '\n') {
                    out.write('\r');
                    out.write('\n');
                } else if (b != '\r') {
                    out.write(b);
                }
            }
        }
        out.flush();
    }

    @Override
    public String toString() {
        return status + " " + meta + " " + new String(body, StandardCharsets.UTF_8);
    }

    public byte[] getBody(){
        return body;
    }

}