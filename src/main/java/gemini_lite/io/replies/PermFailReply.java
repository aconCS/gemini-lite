package gemini_lite.io.replies;

import gemini_lite.engine.states.ClientState;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.GeminiSyntaxException;

import java.io.IOException;
import java.io.OutputStream;

public class PermFailReply extends Reply {

    public PermFailReply(int status, String errorMsg) throws GeminiSyntaxException {
        super(status, errorMsg);
        throw new GeminiSyntaxException(59, errorMsg);
    }

    @Override
    public void format(OutputStream out) throws IOException {
        writeHeader(out);
    }

    @Override
    public String toString() {
        return "";
    }

    @Override
    public void handle(ClientState state) {

    }
}
