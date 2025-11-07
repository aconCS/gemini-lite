package gemini_lite.io.replies;

import gemini_lite.engine.states.ClientState;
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
            out.write(body);
        }
    }

    @Override
    public String toString() {
        return getBody();
    }

    public String getBody(){
        return new String(body, StandardCharsets.UTF_8);
    }

    @Override
    public void handle(ClientState state) {

    }
}