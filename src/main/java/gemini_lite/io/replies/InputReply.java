package gemini_lite.io.replies;

import gemini_lite.engine.states.ClientState;
import gemini_lite.io.Reply;

import java.io.IOException;
import java.io.OutputStream;

public class InputReply extends Reply {

    public InputReply(int status, String prompt) {
        super(status, prompt);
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
