package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Reply;
import gemini_lite.io.exceptions.GeminiSyntaxException;

import java.io.IOException;
import java.rmi.ServerError;

public class AwaitingReplyState implements ClientState{
    @Override
    public void handle(ClientContext ctx) {
        try {
            Reply reply = Reply.parse(ctx.getInputStream());
            ctx.setReply(reply);
        } catch (GeminiSyntaxException e) {
            System.err.println("Status: " + e.getStatusCode() + "\nSyntax Error: " + e.getMessage());
            ctx.setError(e);
        } catch (IOException e) {
            System.err.println("Status: 50" + "\nI/O Error: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new ProcessingReplyState();
    }
}
