package gemini_lite.client_engine.states;

import gemini_lite.client_engine.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.InvalidGeminiException;
import gemini_lite.io.exceptions.ProxyException;

import java.io.IOException;

public class AwaitingReplyState implements ClientState{
    @Override
    public void handle(ClientContext ctx) {
        try {
            Reply reply = Reply.parse(ctx.getUpstreamIn());
            ctx.setReply(reply);
        } catch (InvalidGeminiException e) {
            System.err.println("Syntax Error while parsing reply: " + e.getMessage());
            ctx.setError(e);
        } catch (IOException e) {
            System.err.println("I/O Error while receiving reply: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new ProcessingReplyState();
    }
}
