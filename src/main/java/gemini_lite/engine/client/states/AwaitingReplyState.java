package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.InvalidGeminiException;

import java.io.IOException;

public class AwaitingReplyState implements ClientState{
    @Override
    public void handle(ClientContext ctx) {
        try {
            Reply reply = Reply.parse(ctx.getInputStream());
            ctx.setReply(reply);
            System.err.println("I HAVE RECEIVED REPLY: " + reply);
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
