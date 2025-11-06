package gemini_lite.io.replies;

import gemini_lite.io.Reply;

import java.io.IOException;
import java.io.OutputStream;

public class SuccessReply extends Reply {
    String body;

    public SuccessReply(int status, String mime, String body){
        super(status, mime);
        this.body = body;
    }

    @Override
    public void format(OutputStream out) throws IOException {

    }

    @Override
    public void handle(String state) {

    }
}
