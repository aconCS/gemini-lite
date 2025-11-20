package gemini_lite.engine.client.states;

import gemini_lite.engine.client.ClientContext;
import gemini_lite.io.Request;
import gemini_lite.io.exceptions.InvalidGeminiException;

import java.io.IOException;

public class SendingRequestState implements ClientState{
    @Override
    public void handle(ClientContext ctx) {
        try {
            Request request = new Request(ctx.getURI());
            request.format(ctx.getOutputStream());

        } catch (InvalidGeminiException e) {
            System.err.println("Protocol error: " + e.getMessage());
            ctx.setError(e);
        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
            ctx.setError(e);
        }
    }

    @Override
    public ClientState next(ClientContext ctx) {
        if (ctx.hasError()) return new ErrorState();
        return new AwaitingReplyState();
    }
}
